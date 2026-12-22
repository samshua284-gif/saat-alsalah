package com.saat.alsalah;
import android.app.ActivityManager;
import android.app.LocaleManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.LocaleList;

/** لغة التطبيق المختارة في إعداداته تحكم الاسم تحت الأيقونة ومعاينة
 *  نافذة إضافة الودجت، لا لغة الهاتف.
 *  1.57 زامنت لغة النظام لكل تطبيق (LocaleManager) وحدها، فبقيت
 *  المعاينة إنجليزية والتطبيق عربي في لقطة Hilal — نافذة الإضافة عند
 *  سامسونج لا تتبع تلك المزامنة. 1.58: لكل لغة مدخلها الخاص باسمها
 *  ومعاينتها ثابتة اللغة (MainAr/PrayerWidget وMainEn/PrayerWidgetEn)،
 *  ويُفعَّل مدخل لغة التطبيق ويُعطَّل الآخر، فتظهر المعاينة والاسم
 *  بلغة التطبيق على كل هاتف. مزامنة LocaleManager تبقى معها.
 *  ودجت موضوع على الشاشة من المدخل الآخر لا يُعطَّل مدخله حتى لا
 *  يحذفه النظام؛ يرسم بلغة التطبيق دائمًا، ويُعطَّل مدخله عند أول
 *  مزامنة بعد إزالته.
 *  1.59: بلاغ Hilal «عند تغيير اللغه التطبيق يخرج» — تعطيل مدخل
 *  الأيقونة الذي فُتح منه التطبيق وهو في الواجهة يُغلق مهمته عند
 *  سامسونج رغم DONT_KILL_APP، ونبضة الدقيقة (AlarmReceiver) كانت
 *  ستفعله أيضًا. فالمزامنة أثناء الواجهة تُؤجَّل كلها (المداخل ولغة
 *  النظام) وتُطبَّق عند مغادرة التطبيق (onStop بلا تغيير إعدادات)،
 *  فيبقى مفتوحًا عند تغيير اللغة ويتبع الاسم والمعاينة بعد الخروج.
 *  1.60: بلاغ Hilal «الان التطبيق يختفي من الخلفيه» — تعطيل مدخل
 *  الأيقونة عند المغادرة حذف مهمته من الخلفية (المهمة مفتوحة من ذلك
 *  المدخل). فلا يُعطَّل مدخل أيقونة ما دامت مهمة مفتوحة منه في
 *  الخلفية؛ يُفعَّل مدخل اللغة الجديدة ويبقى القديم حتى تُغلق المهمة
 *  من الخلفية، فتعطّله أول مزامنة بعدها (نبضة الودجت كل دقيقة). */
public final class AppLocale {
    private AppLocale(){}
    /** التطبيق في الواجهة الآن: لا تعطيل لمدخله حتى يغادرها (1.59) */
    private static volatile boolean foreground=false;
    public static void foregroundStarted(){ foreground=true; }
    public static void foregroundStopped(Context ctx,int lang){
        foreground=false;
        sync(ctx,lang);
    }
    public static void sync(Context ctx,int lang){
        if(foreground) return; // تُطبَّق عند مغادرة الواجهة
        boolean en=Lang.isEn(lang);
        syncSystemLocale(ctx,en);
        syncComponents(ctx,en);
    }
    private static void syncSystemLocale(Context ctx,boolean en){
        if(Build.VERSION.SDK_INT<Build.VERSION_CODES.TIRAMISU) return;
        try{
            LocaleManager mgr=ctx.getSystemService(LocaleManager.class);
            if(mgr==null) return;
            String tag=en?"en":"ar";
            LocaleList current=mgr.getApplicationLocales();
            if(current!=null&&!current.isEmpty()
                    &&tag.equals(current.get(0).getLanguage())) return;
            mgr.setApplicationLocales(LocaleList.forLanguageTags(tag));
        }catch(Exception ignored){}
    }
    private static void syncComponents(Context ctx,boolean en){
        try{
            PackageManager pm=ctx.getPackageManager();
            String pkg=ctx.getPackageName();
            ComponentName mainAr=new ComponentName(pkg,pkg+".MainAr");
            ComponentName mainEn=new ComponentName(pkg,pkg+".MainEn");
            ComponentName widgetAr=new ComponentName(ctx,PrayerWidget.class);
            ComponentName widgetEn=new ComponentName(ctx,PrayerWidgetEn.class);
            // التفعيل قبل التعطيل حتى لا يبقى الهاتف لحظة بلا مدخل
            setEnabled(pm,en?mainEn:mainAr,true,!en);
            setEnabled(pm,en?widgetEn:widgetAr,true,!en);
            ComponentName otherMain=en?mainAr:mainEn;
            if(!hasTaskFrom(ctx,otherMain))
                setEnabled(pm,otherMain,false,en);
            ComponentName otherWidget=en?widgetAr:widgetEn;
            if(!hasPlacedWidgets(ctx,otherWidget))
                setEnabled(pm,otherWidget,false,en);
        }catch(Exception ignored){}
    }
    /** مهمة في الخلفية مفتوحة من هذا المدخل: تعطيله يحذفها (1.60) */
    private static boolean hasTaskFrom(Context ctx,ComponentName alias){
        try{
            ActivityManager am=ctx.getSystemService(ActivityManager.class);
            if(am==null) return true;
            for(ActivityManager.AppTask t:am.getAppTasks()){
                ActivityManager.RecentTaskInfo info=t.getTaskInfo();
                if(info!=null&&info.baseIntent!=null
                        &&alias.equals(info.baseIntent.getComponent()))
                    return true;
            }
            return false;
        }catch(Exception e){ return true; }
    }
    private static boolean hasPlacedWidgets(Context ctx,ComponentName provider){
        try{
            int[] ids=AppWidgetManager.getInstance(ctx).getAppWidgetIds(provider);
            return ids!=null&&ids.length>0;
        }catch(Exception e){ return true; }
    }
    /** manifestDefault: حالة المكوّن في المانيفست، لأن DEFAULT تعنيها */
    private static void setEnabled(PackageManager pm,ComponentName c,
            boolean enable,boolean manifestDefault){
        int state=pm.getComponentEnabledSetting(c);
        boolean effective=state==PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            ||(state==PackageManager.COMPONENT_ENABLED_STATE_DEFAULT&&manifestDefault);
        if(effective==enable) return;
        pm.setComponentEnabledSetting(c,
            enable?PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                  :PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP);
    }
}
