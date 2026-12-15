package com.saat.alsalah;

/** جدولة نبضة الودجت الدقيقة (1.33): النبضة القادمة بعد نصف
 *  ثانية من بداية الدقيقة التالية، حتى يتغيّر العدّاد مع
 *  دقيقة الهاتف نفسها لا قبلها. حساب صافٍ بلا أندرويد
 *  ليُختبر على المضيف. */
public final class TickSchedule {
    private TickSchedule(){}
    public static long nextTickAt(long nowMs){
        return (nowMs/60000+1)*60000+500;
    }
}
