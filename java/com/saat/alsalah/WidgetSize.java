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
    /** حرف ص/م أو AM/PM جانب العدّاد، يصغر معه في الإنجليزية بالنسبة نفسها */
    public static int amPmSp(int size,boolean en){
        if(size==SMALL) return en?13:16;
        if(size==MEDIUM) return en?16:21;
        return en?18:24;
    }
}
