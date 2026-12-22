package com.saat.alsalah;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.Calendar;
import java.util.TimeZone;

public final class Prefs {
    public String city="أدم"; public double lat=22.3833, lng=57.5333;
    /** 1.68: اسم المكان بالإنجليزية جانب العربي المحفوظ في city،
     *  فيظهر كلٌّ في لغته في اللوحة والودجت ولو كان بلدًا آخر */
    public String cityEn="";
    private float loadedLat, loadedLng;
    public int method=0, asrFactor=1, theme=Themes.DESERT;
    public boolean adhan=false, autoLoc=false;
    public int adhanVolume=AdhanVolume.DEFAULT;
    public int lang=Lang.AR;
    /** 1.75: نسخة تسمية المكان؛ الأقدم يُعاد جلبه بأقرب مكان
     *  مسمى، ولا تُرفع إلا بعد اكتمال بحث الأقرب فعلًا */
    public int nameVer=0;
    private final SharedPreferences sp;
    public Prefs(Context c){
        sp=c.getSharedPreferences("saat",Context.MODE_PRIVATE);
        city=sp.getString("city",city); cityEn=sp.getString("cityEn","");
        lat=sp.getFloat("lat",(float)lat);
        lng=sp.getFloat("lng",(float)lng); method=sp.getInt("method",0);
        asrFactor=sp.getInt("asr",1); adhan=sp.getBoolean("adhan",false);
        autoLoc=sp.getBoolean("autoLoc",false);
        theme=Themes.clamp(sp.getInt("theme",Themes.DESERT));
        adhanVolume=AdhanVolume.clamp(sp.getInt("adhanVolume",AdhanVolume.DEFAULT));
        lang=Lang.clamp(sp.getInt("lang",Lang.AR));
        nameVer=sp.getInt("nameVer",0);
        // اسم عام محفوظ مع إحداثيات قرب مدينة معروفة: يظهر اسمها فورًا
        // في اللوحة والودجت دون انتظار إعادة تحديد الموقع
        String healed=CityName.heal(city,lat,lng);
        if(!healed.equals(city)) cityEn="";
        city=healed;
        loadedLat=(float)lat; loadedLng=(float)lng;
    }
    /** اسم المكان بلغة العرض في اللوحة والودجت */
    public String displayCity(boolean en){
        return ReverseName.display(city,cityEn,en);
    }
    public void save(){
        // إحداثيات جديدة: الاسم الإنجليزي القديم لمكان آخر فيُمسح
        // حتى يجلب الترميز العكسي اسم المكان الجديد باللغتين
        if((float)lat!=loadedLat||(float)lng!=loadedLng){ cityEn=""; nameVer=0; }
        loadedLat=(float)lat; loadedLng=(float)lng;
        sp.edit().putString("city",city).putString("cityEn",cityEn).putFloat("lat",(float)lat).putFloat("lng",(float)lng)
          .putInt("method",method).putInt("asr",asrFactor).putBoolean("adhan",adhan)
          .putBoolean("autoLoc",autoLoc).putInt("theme",Themes.clamp(theme))
          .putInt("adhanVolume",AdhanVolume.clamp(adhanVolume))
          .putInt("lang",Lang.clamp(lang))
          .putInt("nameVer",nameVer).apply();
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
    public static String hijri(Calendar cal){ return Lang.hijri(cal,false); }
    public static String hijri(Calendar cal,boolean en){ return Lang.hijri(cal,en); }
    public static String remaining(long ms){ return Lang.remaining(ms,false); }
    public static String remaining(long ms,boolean en){ return Lang.remaining(ms,en); }
}
