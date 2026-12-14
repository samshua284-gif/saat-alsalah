package com.saat.alsalah;

/** حساب فلكي لمواقيت الصلاة دون اتصال (خوارزمية PrayTimes المعروفة). */
public final class PrayerCalc {
    public static final String[] NAMES_AR = {"الفجر","الشروق","الظهر","العصر","المغرب","العشاء"};
    public static final String[] NAMES_EN = {"AL Fajr","Ishraq","Dhuhr","AL Asr","Maghrib","AL Isha"};

    public static final class Method {
        public final String name; public final double fajrAngle, ishaAngle;
        public final int ishaIntervalMin; public final int[] adjustMin;
        Method(String n,double f,double i,int interval,int[] adj){
            name=n; fajrAngle=f; ishaAngle=i; ishaIntervalMin=interval; adjustMin=adj;
        }
    }
    public static final Method[] METHODS = {
        // وزارة الأوقاف والشؤون الدينية - عُمان: ١٨/١٨ واحتياط ٥ دقائق للظهر والعصر والمغرب
        new Method("عُمان — وزارة الأوقاف (١٨°/١٨° +٥ احتياط)",18,18,0,new int[]{0,0,5,5,5,0}),
        new Method("رابطة العالم الإسلامي (١٨°/١٧°)",18,17,0,new int[]{0,0,0,0,0,0}),
        new Method("الخليج (١٩٫٥° والعشاء بعد المغرب ٩٠ دقيقة)",19.5,0,90,new int[]{0,0,0,0,0,0}),
        new Method("أم القرى — مكة (١٨٫٥° والعشاء بعد المغرب ٩٠ دقيقة)",18.5,0,90,new int[]{0,0,0,0,0,0}),
        new Method("الهيئة المصرية (١٩٫٥°/١٧٫٥°)",19.5,17.5,0,new int[]{0,0,0,0,0,0}),
        new Method("أمريكا الشمالية ISNA (١٥°/١٥°)",15,15,0,new int[]{0,0,0,0,0,0}),
    };

    private static double dtr(double d){return d*Math.PI/180.0;}
    private static double rtd(double r){return r*180.0/Math.PI;}
    private static double fix(double a,double n){return a-n*Math.floor(a/n);}

    private static double julian(int y,int m,int d){
        if(m<=2){y-=1;m+=12;}
        int A=y/100; int B=2-A+A/4;
        return (int)(365.25*(y+4716))+(int)(30.6001*(m+1))+d+B-1524.5;
    }
    /** يعيد {الميل، معادلة الوقت بالساعات} */
    private static double[] sunPos(double jd){
        double D=jd-2451545.0;
        double g=fix(357.529+0.98560028*D,360);
        double q=fix(280.459+0.98564736*D,360);
        double L=fix(q+1.915*Math.sin(dtr(g))+0.020*Math.sin(dtr(2*g)),360);
        double e=23.439-0.00000036*D;
        double RA=fix(rtd(Math.atan2(Math.cos(dtr(e))*Math.sin(dtr(L)),Math.cos(dtr(L))))/15.0,24);
        double decl=rtd(Math.asin(Math.sin(dtr(e))*Math.sin(dtr(L))));
        double eqT=q/15.0-RA;
        if(eqT>12)eqT-=24;
        return new double[]{decl,eqT};
    }

    /** مواقيت اليوم بالساعات العشرية بالتوقيت المحلي: فجر، شروق، ظهر، عصر، مغرب، عشاء */
    public static double[] compute(int year,int month,int day,double lat,double lng,
                                   double tzHours,int methodIdx,int asrFactor){
        Method m=METHODS[Math.max(0,Math.min(methodIdx,METHODS.length-1))];
        final double jd=julian(year,month,day)-lng/(15.0*24.0);
        java.util.function.DoubleUnaryOperator midday=t->fix(12-sunPos(jd+t/24.0)[1],24);
        java.util.function.BiFunction<Double,Double,Double> angleTime=(angle,dir)->{
            double t = dir<0?5:18;
            double decl=sunPos(jd+t/24.0)[0];
            double cosH=(-Math.sin(dtr(angle))-Math.sin(dtr(decl))*Math.sin(dtr(lat)))
                        /(Math.cos(dtr(decl))*Math.cos(dtr(lat)));
            cosH=Math.max(-1,Math.min(1,cosH));
            return midday.applyAsDouble(t)+dir*(rtd(Math.acos(cosH))/15.0);
        };
        double fajr=angleTime.apply(m.fajrAngle,-1.0);
        double sunrise=angleTime.apply(0.833,-1.0);
        double dhuhr=midday.applyAsDouble(12);
        double decl=sunPos(jd+13.0/24.0)[0];
        double asrAngle=-rtd(Math.atan(1.0/(asrFactor+Math.tan(dtr(Math.abs(lat-decl))))));
        double asr=angleTime.apply(asrAngle,1.0);
        double maghrib=angleTime.apply(0.833,1.0);
        double isha = m.ishaIntervalMin>0 ? maghrib+m.ishaIntervalMin/60.0
                                          : angleTime.apply(m.ishaAngle,1.0);
        double[] out={fajr,sunrise,dhuhr,asr,maghrib,isha};
        double adj=tzHours-lng/15.0;
        for(int i=0;i<6;i++) out[i]=fix(out[i]+adj+m.adjustMin[i]/60.0,24);
        return out;
    }

    /** مؤشر الصلاة القادمة (الشروق لا يُعد صلاة قادمة للتنبيه لكنه يظهر في الجدول) */
    public static int nextIndex(double[] times,double nowHours,boolean includeSunrise){
        for(int i=0;i<6;i++){
            if(i==1&&!includeSunrise) continue;
            if(times[i]>nowHours) return i;
        }
        return -1; // القادمة فجر الغد
    }
    public static String fmt(double hours){
        int total=(int)Math.round(hours*60);
        total=((total%1440)+1440)%1440;
        return String.format(java.util.Locale.US,"%d:%02d",total/60,total%60);
    }
}
