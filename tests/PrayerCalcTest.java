import com.saat.alsalah.PrayerCalc;
public class PrayerCalcTest {
    static int pass=0,fail=0;
    static void eq(String name,Object got,Object want){
        if(got.equals(want)){pass++;System.out.println("PASS "+name+" = "+got);}
        else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a){
        // أدم 14 ديسمبر 2026 بطريقة عُمان — مقابل المنشور: 5:21 6:41 12:09 15:12 17:33 18:48
        double[] t=PrayerCalc.compute(2026,12,14,22.3833,57.5333,4,0,1);
        String[] want={"5:21","6:41","12:09","15:12","17:33","18:48"};
        for(int i=0;i<6;i++) eq("Adam14Dec "+PrayerCalc.NAMES_EN[i],PrayerCalc.fmt(t[i]),want[i]);
        // ترتيب المواقيت وعدم انكسارها عبر السنة
        boolean ordered=true;
        for(int m=1;m<=12;m++)for(int d=1;d<=28;d+=9){
            double[] x=PrayerCalc.compute(2026,m,d,22.3833,57.5333,4,0,1);
            for(int i=1;i<6;i++) if(!(x[i]>x[i-1])) ordered=false;
        }
        eq("ordered all year",ordered,true);
        // القادمة: بعد العشاء لا شيء اليوم، وقبل الفجر الفجر، والشروق مستبعد
        eq("next after isha",PrayerCalc.nextIndex(t,20,false),-1);
        eq("next before fajr",PrayerCalc.nextIndex(t,4,false),0);
        eq("next skips sunrise",PrayerCalc.nextIndex(t,6.0,false),2);
        // طريقة أخرى تغيّر الفجر فعلًا، والعصر الحنفي أخر من الجمهور
        double[] mwl=PrayerCalc.compute(2026,12,14,22.3833,57.5333,4,1,1);
        eq("MWL dhuhr no precaution",PrayerCalc.fmt(mwl[2]),"12:04");
        double[] hanafi=PrayerCalc.compute(2026,12,14,22.3833,57.5333,4,0,2);
        eq("hanafi asr later",hanafi[3]>t[3]+0.5,true);
        // موقع آخر: صلالة مغربها أخر من أدم
        double[] sal=PrayerCalc.compute(2026,12,14,17.0151,54.0924,4,0,1);
        eq("Salalah maghrib later",sal[4]>t[4],true);
        System.out.println("PASS="+pass+" FAIL="+fail);
        if(fail>0)System.exit(1);
    }
}
