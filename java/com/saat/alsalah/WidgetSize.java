package com.saat.alsalah;

/** اختيار تخطيط الودجت بحسب حجمه الفعلي على الشاشة الرئيسية. */
public final class WidgetSize {
    public static final int SMALL=0, MEDIUM=1, LARGE=2;
    private WidgetSize(){}
    public static int layoutFor(int minWidthDp,int minHeightDp){
        if(minHeightDp<100||minWidthDp<170) return SMALL;
        if(minHeightDp<175) return MEDIUM;
        return LARGE;
    }
    /** حجم عدّاد ساعة الودجت: في الإنجليزية أصغر قليلًا منه في العربية
     *  (1.15: بدا كبيرًا في لقطة Hilal؛ 1.21: صُغّر قليلًا أخرى مع
     *  الصفر البادئ «06:13»)، ويُضبط صراحة في كل تحديث
     *  حتى يعود لحجمه العربي عند الرجوع للعربية */
    public static int clockSp(int size,boolean en){
        if(size==SMALL) return en?20:26;
        if(size==MEDIUM) return en?26:34;
        return en?31:40;
    }
    // 1.24: عند تصغير الودجت كانت الخطوط الثابتة تتجاوز ارتفاعه
    // فتُقصّ الأسطر أسفل «القادمة» (لقطة Hilal). الآن تُصغَّر كل
    // الأسطر بنسبة واحدة تلائم الارتفاع والعرض الفعليين، فتظهر
    // المعلومات الأساسية كاملة بلا قص.
    public static final int HIJRI=0,NEXT=1,COUNTDOWN=2,TIMES=3;
    /** الحجم الاسمي لأسطر المعلومات في كل تخطيط */
    public static int lineSp(int size,int line){
        if(size==SMALL) return line==NEXT?15:line==COUNTDOWN?13:0;
        if(size==MEDIUM) return line==HIJRI?13:line==NEXT?17:line==COUNTDOWN?14:0;
        return line==HIJRI?14:line==NEXT?18:line==COUNTDOWN?15:12;
    }
    static int paddingDp(int size){ return size==SMALL?16:size==MEDIUM?20:24; }
    /** سطر المتبقي يختفي وحده في أصغر الأحجام حتى يبقى العدّاد
     *  والقادمة ظاهرين كاملين بدل قصّ الكل */
    public static boolean showCountdown(int size,int w,int h){
        return !(size==SMALL&&(h<58||w<120));
    }
    /** نسبة تصغير الأسطر لتلائم الحجم الفعلي، ١ عند كفاية الحجم */
    public static double fitScale(int size,boolean en,int w,int h){
        double sum=Math.max(clockSp(size,en),amPmSp(size,en))
            +lineSp(size,HIJRI)+lineSp(size,NEXT)
            +(showCountdown(size,w,h)?lineSp(size,COUNTDOWN):0)
            +(size==LARGE?2*lineSp(size,TIMES):0);
        double availH=Math.max(20,h-paddingDp(size)-4);
        double scale=availH/(sum*1.30);
        double availW=Math.max(40,w-paddingDp(size));
        double clockRowW=clockSp(size,en)*3.1+amPmSp(size,en)*1.4+6;
        scale=Math.min(scale,availW/clockRowW);
        scale=Math.min(scale,availW/(lineSp(size,NEXT)*11.0));
        return Math.max(0.32,Math.min(1.0,scale));
    }
    public static int scaledSp(int nominal,double scale){
        return Math.max(8,(int)(nominal*scale));
    }
    /** الارتفاع التقديري للمحتوى بعد التصغير، للاختبار */
    public static double contentHeightDp(int size,boolean en,int w,int h){
        double sc=fitScale(size,en,w,h);
        double sum=Math.max(scaledSp(clockSp(size,en),sc),scaledSp(amPmSp(size,en),sc))
            +(lineSp(size,HIJRI)>0?scaledSp(lineSp(size,HIJRI),sc):0)
            +scaledSp(lineSp(size,NEXT),sc)
            +(showCountdown(size,w,h)?scaledSp(lineSp(size,COUNTDOWN),sc):0)
            +(size==LARGE?2*scaledSp(lineSp(size,TIMES),sc):0);
        return sum*1.30+paddingDp(size);
    }
    /** حرف ص/م أو AM/PM جانب العدّاد، يصغر معه في الإنجليزية بالنسبة نفسها */
    public static int amPmSp(int size,boolean en){
        if(size==SMALL) return en?13:16;
        if(size==MEDIUM) return en?16:21;
        return en?18:24;
    }
}
