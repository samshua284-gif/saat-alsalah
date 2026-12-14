package com.saat.alsalah;

/** منطق اختيار موقع GPS مرة واحدة — نقي بلا أندرويد ليُختبر على المضيف.
 *  لا تتبع مستمر: لقطة واحدة تُحفظ إحداثياتها ثم يعمل التطبيق دون اتصال. */
public final class GpsFix {
    public static final int NONE=0, NETWORK=1, GPS=2;
    /** موقع حديث دقيق يُستعمل فورًا دون انتظار لقطة جديدة */
    public static final long FRESH_AGE_MS=2*60*1000L;
    public static final float FRESH_ACCURACY_M=200f;
    /** آخر موقع معروف يصلح احتياطًا عند انتهاء الانتظار إن لم يكن قديمًا جدًا */
    public static final long FALLBACK_AGE_MS=6*60*60*1000L;
    public static final float FALLBACK_ACCURACY_M=20000f;
    /** أقصى انتظار للقطة جديدة قبل الاحتياط أو رسالة الفشل */
    public static final long TIMEOUT_MS=30*1000L;

    private GpsFix(){}

    /** أي مزوّد نطلب منه اللقطة: GPS أولًا، ثم الشبكة، وإلا لا شيء (الموقع مطفأ) */
    public static int chooseProvider(boolean gpsEnabled,boolean networkEnabled){
        if(gpsEnabled) return GPS;
        if(networkEnabled) return NETWORK;
        return NONE;
    }
    public static boolean validCoords(double lat,double lng){
        return !Double.isNaN(lat)&&!Double.isNaN(lng)
            &&lat>=-90&&lat<=90&&lng>=-180&&lng<=180
            &&!(lat==0&&lng==0);
    }
    /** حديث ودقيق بما يكفي لمواقيت صلاة، فيُستعمل فورًا */
    public static boolean isFresh(double lat,double lng,long ageMs,float accuracyM){
        return validCoords(lat,lng)&&ageMs>=-60*1000L&&ageMs<=FRESH_AGE_MS
            &&accuracyM>0&&accuracyM<=FRESH_ACCURACY_M;
    }
    /** يصلح احتياطًا عند انتهاء الانتظار */
    public static boolean isUsableFallback(double lat,double lng,long ageMs,float accuracyM){
        return validCoords(lat,lng)&&ageMs>=-60*1000L&&ageMs<=FALLBACK_AGE_MS
            &&(accuracyM<=0||accuracyM<=FALLBACK_ACCURACY_M);
    }
    /** هل اللقطة الجديدة أفضل من الحالية؟ الأحدث كثيرًا يفوز، وإلا الأدق */
    public static boolean isBetter(long newAgeMs,float newAccM,long oldAgeMs,float oldAccM){
        if(oldAgeMs<0) return true;
        if(newAgeMs+2*60*1000L<oldAgeMs) return true;   // أحدث بدقيقتين فأكثر
        if(oldAgeMs+2*60*1000L<newAgeMs) return false;  // أقدم كثيرًا
        float na=newAccM>0?newAccM:Float.MAX_VALUE;
        float oa=oldAccM>0?oldAccM:Float.MAX_VALUE;
        return na<oa;
    }
    /** اسم الموقع المحفوظ بعد لقطة GPS */
    public static String cityName(){ return "موقعي (GPS)"; }
    /** مسافة معتبرة تستحق تحديث المواقيت عند الانتقال لمنطقة أخرى */
    public static final double MOVE_THRESHOLD_M=5000;
    /** مراقبة اقتصادية: لا لقطة قبل ربع ساعة ولا قبل ٣ كم حركة */
    public static final long AUTO_MIN_TIME_MS=15*60*1000L;
    public static final float AUTO_MIN_DIST_M=3000f;
    public static double haversineMeters(double lat1,double lng1,double lat2,double lng2){
        double r=6371000, dLat=Math.toRadians(lat2-lat1), dLng=Math.toRadians(lng2-lng1);
        double a=Math.sin(dLat/2)*Math.sin(dLat/2)
            +Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))
            *Math.sin(dLng/2)*Math.sin(dLng/2);
        return 2*r*Math.asin(Math.min(1,Math.sqrt(a)));
    }
    public static boolean movedEnough(double oldLat,double oldLng,double newLat,double newLng){
        return validCoords(newLat,newLng)
            &&haversineMeters(oldLat,oldLng,newLat,newLng)>=MOVE_THRESHOLD_M;
    }
}
