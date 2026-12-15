package com.saat.alsalah;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.TimeZone;

public final class Prefs {
    public String city="أدم"; public double lat=22.3833, lng=57.5333;
    public int method=0, asrFactor=1, theme=Themes.DESERT;
    public boolean adhan=false, autoLoc=false;
    public int adhanVolume=AdhanVolume.DEFAULT;
    private final SharedPreferences sp;
    public Prefs(Context c){
        sp=c.getSharedPreferences("saat",Context.MODE_PRIVATE);
        city=sp.getString("city",city); lat=sp.getFloat("lat",(float)lat);
        lng=sp.getFloat("lng",(float)lng); method=sp.getInt("method",0);
        asrFactor=sp.getInt("asr",1); adhan=sp.getBoolean("adhan",false);
        autoLoc=sp.getBoolean("autoLoc",false);
        theme=Themes.clamp(sp.getInt("theme",Themes.DESERT));
        adhanVolume=AdhanVolume.clamp(sp.getInt("adhanVolume",AdhanVolume.DEFAULT));
    }
    public void save(){
        sp.edit().putString("city",city).putFloat("lat",(float)lat).putFloat("lng",(float)lng)
          .putInt("method",method).putInt("asr",asrFactor).putBoolean("adhan",adhan)
          .putBoolean("autoLoc",autoLoc).putInt("theme",Themes.clamp(theme))
          .putInt("adhanVolume",AdhanVolume.clamp(adhanVolume)).apply();
    }
    public static double tzHours(Calendar cal){
        return TimeZone.getDefault().getOffset(cal.getTimeInMillis())/3600000.0;
    }
    public double[] timesFor(Calendar cal){
        return PrayerCalc.compute(cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)+1,
            cal.get(Calendar.DAY_OF_MONTH),lat,lng,tzHours(cal),method,asrFactor);
    }
    /** {مؤشر الصلاة القادمة، وقتها بالملي ثانية} */
    public long[] nextPrayer(long nowMs){
        Calendar cal=Calendar.getInstance(); cal.setTimeInMillis(nowMs);
        double nowH=cal.get(Calendar.HOUR_OF_DAY)+cal.get(Calendar.MINUTE)/60.0
                   +cal.get(Calendar.SECOND)/3600.0;
        double[] t=timesFor(cal);
        int idx=PrayerCalc.nextIndex(t,nowH,false);
        if(idx>=0) return new long[]{idx, atTime(cal,t[idx])};
        cal.add(Calendar.DAY_OF_YEAR,1);
        double[] tm=timesFor(cal);
        return new long[]{0, atTime(cal,tm[0])};
    }
    public static long atTime(Calendar day,double hours){
        Calendar c=(Calendar)day.clone();
        int totalMin=(int)Math.round(hours*60);
        c.set(Calendar.HOUR_OF_DAY,totalMin/60); c.set(Calendar.MINUTE,totalMin%60);
        c.set(Calendar.SECOND,0); c.set(Calendar.MILLISECOND,0);
        return c.getTimeInMillis();
    }
    public static String hijri(Calendar cal){
        try{
            java.time.LocalDate ld=java.time.LocalDate.of(cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH)+1,cal.get(Calendar.DAY_OF_MONTH));
            java.time.chrono.HijrahDate hd=java.time.chrono.HijrahDate.from(ld);
            String[] months={"محرم","صفر","ربيع الأول","ربيع الآخر","جمادى الأولى","جمادى الآخرة",
                "رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
            return hd.get(java.time.temporal.ChronoField.DAY_OF_MONTH)+" "
                 +months[hd.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1]+" "
                 +hd.get(java.time.temporal.ChronoField.YEAR)+" هـ";
        }catch(Exception e){ return ""; }
    }
    public static String remaining(long ms){
        if(ms<0)ms=0;
        long s=ms/1000, h=s/3600, m=(s%3600)/60, sec=s%60;
        if(h>0) return h+" ساعة و"+m+" دقيقة";
        if(m>0) return m+" دقيقة و"+sec+" ثانية";
        return sec+" ثانية";
    }
}
