package com.saat.alsalah;
import android.app.LocaleManager;
import android.content.Context;
import android.os.Build;
import android.os.LocaleList;

/** 1.57: لغة التطبيق المختارة في إعداداته تُزامَن مع نظام أندرويد
 *  13+ حتى ترسم نافذة إضافة الودجت معاينتها بلغة التطبيق لا بلغة
 *  الهاتف (لقطة Hilal: التطبيق عربي والمعاينة إنجليزية).
 *  قبل أندرويد 13 لا توجد لغة لكل تطبيق، فتتبع المعاينة لغة الهاتف
 *  وحدها، والودجت الحقيقي بلغة التطبيق دائمًا. */
public final class AppLocale {
    private AppLocale(){}
    public static void sync(Context ctx,int lang){
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.TIRAMISU) return;
        try{
            LocaleManager mgr=ctx.getSystemService(LocaleManager.class);
            if(mgr==null) return;
            String tag=Lang.isEn(lang)?"en":"ar";
            LocaleList current=mgr.getApplicationLocales();
            if(current!=null&&!current.isEmpty()
                    &&tag.equals(current.get(0).getLanguage())) return;
            mgr.setApplicationLocales(LocaleList.forLanguageTags(tag));
        }catch(Exception ignored){}
    }
}
