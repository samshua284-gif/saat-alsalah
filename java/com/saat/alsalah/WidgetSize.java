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
    // 1.25: كل المعلومات في كل الأحجام — العدّاد والهجري والمدينة
    // والقادمة والمتبقي وتواقيت الصلوات كلها — بلا إخفاء أي سطر؛
    // كانت تخطيطات الصغير/المتوسط بلا سطرَي الهجري/التواقيت أصلًا
    // فاختفت عند التصغير ولو صغُرت الخطوط (لقطة Hilal).
    // تُصغَّر كل الأسطر بنسبة واحدة تلائم الحجم الفعلي بلا قص.
    public static final int HIJRI=0,NEXT=1,COUNTDOWN=2,TIMES=3;
    /** الحجم الاسمي لأسطر المعلومات في كل تخطيط */
    public static int lineSp(int size,int line){
        if(size==SMALL) return line==HIJRI?12:line==NEXT?15:line==COUNTDOWN?13:11;
        if(size==MEDIUM) return line==HIJRI?13:line==NEXT?17:line==COUNTDOWN?14:11;
        return line==HIJRI?14:line==NEXT?18:line==COUNTDOWN?15:12;
    }
    static int paddingDp(int size){ return size==SMALL?8:size==MEDIUM?12:24; }
    /** لا سطر يُخفى أبدًا (1.25 بطلب Hilal) */
    public static boolean showCountdown(int size,int w,int h){ return true; }
    /** أسطر تواقيت اليوم عند التفافها في العرض الفعلي */
    public static int timesLines(int size,boolean en,int w,double scale){
        double availW=Math.max(40,w-paddingDp(size));
        double font=Math.max(5,lineSp(size,TIMES)*scale);
        double textW=(en?95:82)*(en?0.54:0.52)*font;
        return Math.max(1,Math.min(6,(int)Math.ceil(textW/availW)));
    }
    private static double nominalSum(int size,boolean en,int w,double scale){
        return Math.max(clockSp(size,en),amPmSp(size,en))
            +lineSp(size,HIJRI)+lineSp(size,NEXT)+lineSp(size,COUNTDOWN)
            +timesLines(size,en,w,scale)*lineSp(size,TIMES);
    }
    /** نسبة تصغير الأسطر لتلائم الحجم الفعلي، ١ عند كفاية الحجم */
    public static double fitScale(int size,boolean en,int w,int h){
        double availH=Math.max(16,h-paddingDp(size)-2);
        double availW=Math.max(40,w-paddingDp(size));
        double scale=1.0;
        for(int i=0;i<6;i++)
            scale=Math.min(scale,availH/(nominalSum(size,en,w,scale)*1.22));
        double clockRowW=clockSp(size,en)*3.1+amPmSp(size,en)*1.4+6;
        scale=Math.min(scale,availW/clockRowW);
        scale=Math.min(scale,availW/(lineSp(size,NEXT)*11.0));
        scale=Math.min(scale,availW/(lineSp(size,HIJRI)*12.0));
        return Math.max(0.18,Math.min(1.0,scale));
    }
    public static int scaledSp(int nominal,double scale){
        return Math.max(5,(int)Math.round(nominal*scale));
    }
    /** الارتفاع التقديري للمحتوى بعد التصغير، للاختبار */
    public static double contentHeightDp(int size,boolean en,int w,int h){
        double sc=fitScale(size,en,w,h);
        double sum=Math.max(scaledSp(clockSp(size,en),sc),scaledSp(amPmSp(size,en),sc))
            +scaledSp(lineSp(size,HIJRI),sc)
            +scaledSp(lineSp(size,NEXT),sc)
            +scaledSp(lineSp(size,COUNTDOWN),sc)
            +timesLines(size,en,w,sc)*scaledSp(lineSp(size,TIMES),sc);
        return sum*1.22+paddingDp(size);
    }
    /** حرف ص/م أو AM/PM جانب العدّاد، يصغر معه في الإنجليزية بالنسبة نفسها */
    public static int amPmSp(int size,boolean en){
        if(size==SMALL) return en?13:16;
        if(size==MEDIUM) return en?16:21;
        return en?18:24;
    }
}
