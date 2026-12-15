package com.saat.alsalah;

/** حجم صوت الأذان المضبوط من التطبيق (٠–١٠٠٪)، منفصل عن حجم صوت الهاتف:
 *  يُترجم إلى درجة قناة المنبّه نفسها أثناء التشغيل ثم يعود حجم المنبّه كما كان. */
public final class AdhanVolume {
    public static final int DEFAULT=80, MIN=0, MAX=100;
    private AdhanVolume(){}
    public static int clamp(int percent){
        return Math.max(MIN,Math.min(MAX,percent));
    }
    /** درجة قناة المنبّه المقابلة للنسبة: ٠٪ صامت، وأي نسبة موجبة درجة واحدة على الأقل */
    public static int streamIndex(int streamMax,int percent){
        if(streamMax<=0) return 0;
        int p=clamp(percent);
        if(p==0) return 0;
        int idx=(int)Math.round(streamMax*p/100.0);
        return Math.max(1,Math.min(streamMax,idx));
    }
}
