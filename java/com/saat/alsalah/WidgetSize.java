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
}
