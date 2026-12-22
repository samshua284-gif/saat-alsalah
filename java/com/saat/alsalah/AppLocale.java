package com.saat.alsalah;
import android.app.LocaleManager;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.LocaleList;
import android.os.PowerManager;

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
 *  من الخلفية، فتعطّله أول مزامنة بعدها (نبضة الودجت كل دقيقة).
 *  1.62: بلاغ Hilal «عند تغيير اللغة يتم إنشاء تطبيق ثاني» — بقاء
 *  المدخلين مفعّلين معًا ظهر أيقونتين، فحُذفا وبقيت أيقونة واحدة
 *  اسمها يتبع LocaleManager. 1.66: بلاغه أن الاسم لا يتبع لغة
 *  التطبيق رغم ذلك — مشغّل سامسونج يقرأ اسم الأيقونة بلغة الهاتف
 *  لا بلغة التطبيق لكل تطبيق. فعاد مدخلا الأيقونة باسمين ثابتين،
 *  لكن التبديل بينهما كان مؤجلًا ما دامت مهمة حية، فلم يتغير
 *  الاسم عند Hilal وبقي عربيًا والتطبيق إنجليزي (1.67). الآن
 *  التبديل عند مغادرة الواجهة مباشرة (المزامنة مؤجلة في الواجهة
 *  وحدها فلا خروج عند تغيير اللغة داخل الإعدادات)، ويُفعَّل
 *  الجديد قبل تعطيل القديم فلا أيقونتان ولا لحظة بلا أيقونة.
 *  مدخلا الودجت باقيان للمعاينة.
 *  1.69: بلاغ Hilal «عند تغيير اللغه في التطبيق يبد كأنه اهتزاز
 *  او انعكاس في الودجت» (فيديو: تبديل داخل الإعدادات ثم خروج
 *  للرئيسية) — تبديل مدخلَي الودجت كان مؤجلًا مع مدخل الأيقونة
 *  حتى مغادرة الواجهة، فيقع أمام عينيه على الشاشة الرئيسية
 *  ويعيد المشغّل ربط الودجت فيومض. صار مدخلا الودجت يُبدَّلان
 *  فورًا ولو في الواجهة (لا خروج منهما، الخروج كان من تعطيل
 *  مدخل الأيقونة المفتوح منه 1.59)، فيستقر الودجت بلغة التطبيق
 *  قبل الخروج، والمؤجل وحده مدخل الأيقونة حتى مغادرة الواجهة. */
public final class AppLocale {
    private AppLocale(){}
    /** التطبيق في الواجهة الآن: لا تعطيل لمدخله حتى يغادرها (1.59) */
    private static volatile boolean foreground=false;
    public static void foregroundStarted(){ foreground=true; }
    public static void foregroundStopped(Context ctx,int lang){
        // 1.70: لا تبديل عند مغادرة الواجهة — يقع على الرئيسية
        // أمام عينيه فيومض الودجت؛ يُطبَّق والشاشة مطفأة
        foreground=false;
    }
    public static void sync(Context ctx,int lang){
        // 1.70: كل تبديل مكوّنات (مدخلا الأيقونة والودجت) ولغة
        // نظام مؤجل حتى إطفاء الشاشة، فلا بثّ تغيّر حزمة يعيد
        // ربط الودجت أمام عينيه. نبضة الدقيقة (AlarmReceiver)
        // توقظ المعالج والشاشة مطفأة فتصل هنا وتُطبّقه، وعند
        // فتح الشاشة يكون الاسم والمعاينة بلغة التطبيق.
        if(screenInteractive(ctx)) return;
        boolean en=Lang.isEn(lang);
        syncSystemLocale(ctx,en);
        syncWidgetProviders(ctx,en);
        try{ syncLauncher(ctx,ctx.getPackageManager(),en); }
        catch(Exception ignored){}
    }
    private static boolean screenInteractive(Context ctx){
        try{
            PowerManager pm=(PowerManager)ctx.getSystemService(
                Context.POWER_SERVICE);
            return pm==null||pm.isInteractive();
        }catch(Exception e){ return true; }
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
    private static void syncWidgetProviders(Context ctx,boolean en){
        try{
            PackageManager pm=ctx.getPackageManager();
            ComponentName widgetAr=new ComponentName(ctx,PrayerWidget.class);
            ComponentName widgetEn=new ComponentName(ctx,PrayerWidgetEn.class);
            // التفعيل قبل التعطيل حتى لا يبقى الهاتف لحظة بلا مدخل
            setEnabled(pm,en?widgetEn:widgetAr,true,!en);
            ComponentName otherWidget=en?widgetAr:widgetEn;
            if(!hasPlacedWidgets(ctx,otherWidget))
                setEnabled(pm,otherWidget,false,en);
        }catch(Exception ignored){}
    }
    /** 1.67: مدخل أيقونة واحد مفعّل أبدًا باسم لغة التطبيق
     *  الثابت، والتبديل عند مغادرة الواجهة مباشرة: تأجيله ما
     *  دامت مهمة حية (1.66) جعل الاسم لا يتغير عند Hilal فبقي
     *  «ساعة الصلاه» والتطبيق إنجليزي. المزامنة لا تصل هنا
     *  والتطبيق في الواجهة (sync تؤجلها) فلا خروج عند تغيير
     *  اللغة داخل الإعدادات (1.59)، ويُفعَّل الجديد قبل تعطيل
     *  القديم فلا أيقونتان معًا (1.62). */
    private static void syncLauncher(Context ctx,PackageManager pm,boolean en){
        ComponentName ar=new ComponentName(ctx,"com.saat.alsalah.MainAr");
        ComponentName enC=new ComponentName(ctx,"com.saat.alsalah.MainEn");
        ComponentName want=en?enC:ar, other=en?ar:enC;
        boolean wantOn=isEnabled(pm,want,!en), otherOn=isEnabled(pm,other,en);
        if(wantOn&&!otherOn) return;
        setEnabled(pm,want,true,!en);
        setEnabled(pm,other,false,en);
    }
    private static boolean isEnabled(PackageManager pm,ComponentName c,
            boolean manifestDefault){
        int state=pm.getComponentEnabledSetting(c);
        return state==PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            ||(state==PackageManager.COMPONENT_ENABLED_STATE_DEFAULT&&manifestDefault);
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
        if(isEnabled(pm,c,manifestDefault)==enable) return;
        pm.setComponentEnabledSetting(c,
            enable?PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                  :PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP);
    }
}
