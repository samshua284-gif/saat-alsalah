import java.nio.file.*;
/** 1.56: نافذة إضافة الودجت ترسم previewLayout/initialLayout وحدهما
 *  بلا تشغيل PrayerWidget، فكل سطر في التخطيطات الثلاثة يحمل نص
 *  معاينة عامًا باللغتين، والودجت الحقيقي يكتب فوقه عند أول تحديث.
 *  لقطة Hilal: النافذة فارغة إلا «ص» لأن بقية النصوص كانت فارغة. */
public class WidgetPreviewTest {
    static int pass=0, fail=0;
    static void ok(String name,boolean cond){
        if(cond) pass++; else {fail++; System.out.println("FAIL "+name);}
    }
    public static void main(String[] a) throws Exception {
        Path src=Paths.get(a.length>0?a[0]
            :System.getProperty("user.home")+"/workspace/prayer-clock");
        String[] layouts={"widget.xml","widget_medium.xml","widget_small.xml"};
        String[][] ids={{"wClock","preview_clock"},{"wAmPm","preview_ampm"},
            {"wHijri","preview_hijri"},{"wNext","preview_next"},
            {"wCountdown","preview_countdown"},{"wTimes","preview_times"}};
        for(String l:layouts){
            String s=Files.readString(src.resolve("res/layout/"+l));
            for(String[] id:ids)
                ok(l+" "+id[0]+" preview text",
                    s.contains("@+id/"+id[0])
                    && s.contains("android:text=\"@string/"+id[1]+"\""));
            ok(l+" no bare ampm",!s.contains("android:text=\"ص\""));
        }
        String info=Files.readString(src.resolve("res/xml/widget_info.xml"));
        ok("previewLayout set",info.contains("android:previewLayout=\"@layout/widget_medium_ar\""));
        ok("initialLayout set",info.contains("android:initialLayout=\"@layout/widget_medium\""));
        for(String v:new String[]{"res/values/strings.xml","res/values-en/strings.xml"}){
            String s=Files.readString(src.resolve(v));
            for(String[] id:ids){
                int i=s.indexOf("name=\""+id[1]+"\">");
                ok(v+" "+id[1]+" non-empty",i>=0
                    && s.charAt(i+("name=\""+id[1]+"\">").length())!='<');
            }
        }
        // الودجت الحقيقي يكتب فوق كل نص معاينة عند التحديث
        String w=Files.readString(src.resolve(
            "java/com/saat/alsalah/PrayerWidget.java"));
        for(String[] id:ids)
            ok("runtime overwrites "+id[0],
                w.contains("setTextViewText(R.id."+id[0]));
        // 1.58: المعاينة والاسم بلغة التطبيق لا لغة الهاتف: لكل لغة
        // مدخلها (alias + ودجت) باسمها ومعاينتها ثابتة اللغة، يُفعَّل
        // حسب لغة التطبيق؛ مزامنة LocaleManager باقية معها.
        // لقطة Hilal: التطبيق عربي والمعاينة إنجليزية رغم 1.57
        String manifest=Files.readString(src.resolve("AndroidManifest.xml"));
        ok("localeConfig declared",manifest.contains(
            "android:localeConfig=\"@xml/locales_config\""));
        String locales=Files.readString(src.resolve("res/xml/locales_config.xml"));
        ok("locales ar+en",locales.contains("android:name=\"ar\"")
            &&locales.contains("android:name=\"en\""));
        String appLocale=Files.readString(src.resolve(
            "java/com/saat/alsalah/AppLocale.java"));
        ok("locale manager sync",appLocale.contains("LocaleManager")
            &&appLocale.contains("setApplicationLocales")
            &&appLocale.contains("Build.VERSION_CODES.TIRAMISU"));
        ok("component toggling",appLocale.contains("setComponentEnabledSetting")
            &&appLocale.contains("DONT_KILL_APP")
            &&appLocale.contains("com.saat.alsalah.MainAr")
            &&appLocale.contains("com.saat.alsalah.MainEn")
            &&appLocale.contains("PrayerWidgetEn.class"));
        ok("placed widget guard",appLocale.contains("hasPlacedWidgets")
            &&appLocale.contains("getAppWidgetIds"));
        for(String f:new String[]{"MainActivity","PrayerWidget","BootReceiver"}){
            String t=Files.readString(src.resolve(
                "java/com/saat/alsalah/"+f+".java"));
            ok(f+" syncs app locale",t.contains("AppLocale.sync("));
        }
        // 1.66: اسم الأيقونة لا يتبع لغة التطبيق عند سامسونج رغم
        // LocaleManager (بلاغ Hilal)؛ مدخلا أيقونة باسمين ثابتين،
        // العربي مفعّل افتراضيًا والإنجليزي معطّل، وMainActivity
        // نفسه بلا مدخل مشغّل — فأيقونة واحدة ظاهرة أبدًا
        ok("launcher aliases fixed labels",
            manifest.split("android.intent.category.LAUNCHER").length-1==2
            &&manifest.contains("<activity-alias android:name=\".MainAr\"")
            &&manifest.contains("android:enabled=\"true\" android:label=\"ساعة الصلاه\"")
            &&manifest.contains("<activity-alias android:name=\".MainEn\"")
            &&manifest.contains("android:enabled=\"false\" android:label=\"Prayer Clock\"")
            &&manifest.split("android:targetActivity=\".MainActivity\"").length-1==2);
        ok("main activity no launcher",
            manifest.contains("<activity android:name=\".MainActivity\"")
            &&manifest.contains("android:label=\"@string/app_name\""));
        ok("widget en provider",manifest.contains(".PrayerWidgetEn")
            &&manifest.contains("@xml/widget_info_en"));
        String infoEn=Files.readString(src.resolve("res/xml/widget_info_en.xml"));
        ok("previewLayout en",infoEn.contains(
            "android:previewLayout=\"@layout/widget_medium_en\""));
        // المعاينتان ثابتتا اللغة: نصوصهما في values وحدها بلا values-en
        String defStrings=Files.readString(src.resolve("res/values/strings.xml"));
        String enStrings=Files.readString(src.resolve("res/values-en/strings.xml"));
        for(String lang:new String[]{"ar","en"}){
            String layout=Files.readString(src.resolve(
                "res/layout/widget_medium_"+lang+".xml"));
            for(String[] id:ids)
                ok("preview "+lang+" "+id[0],layout.contains(
                    "android:text=\"@string/"+id[1]+"_"+lang+"\""));
            // 1.67: لا TextClock في المعاينة — يأخذ أرقام لغة
            // الهاتف وعلامتها فظهر العدّاد الإنجليزي بأرقام عربية
            // و«م» في لقطة Hilal؛ العدّاد عام ثابت اللغة وعلامته
            // AM/PM بالإنجليزية وص/م بالعربية
            ok("preview "+lang+" no textclock",!layout.contains("<TextClock"));
            ok("preview strings "+lang+" fixed",defStrings.contains(
                "name=\"preview_next_"+lang+"\"")
                &&!enStrings.contains("preview_next_"+lang));
        }
        ok("preview ar arabic",defStrings.contains("الصلاة القادمة ووقتها"));
        ok("preview en english",defStrings.contains("Next prayer and its time"));
        ok("preview en marker english",defStrings.contains(
            "name=\"preview_ampm_en\">AM/PM<"));
        ok("preview ar marker arabic",defStrings.contains(
            "name=\"preview_ampm_ar\">ص/م<"));
        // الاسم بلغة التطبيق في الموارد أيضًا
        ok("label ar",defStrings.contains(
            "<string name=\"app_name\">ساعة الصلاه</string>"));
        ok("label en",enStrings.contains(
            "<string name=\"app_name\">Prayer Clock</string>"));
        // 1.59: تغيير اللغة لا يُخرج التطبيق: المزامنة مؤجلة ما دام
        // في الواجهة وتُطبَّق عند مغادرتها، لا عند إعادة إنشائه
        ok("sync deferred in foreground",
            appLocale.contains("private static volatile boolean foreground")
            &&appLocale.contains("foregroundStopped"));
        String mainAct=Files.readString(src.resolve(
            "java/com/saat/alsalah/MainActivity.java"));
        ok("foreground lifecycle",mainAct.contains("AppLocale.foregroundStarted()")
            &&mainAct.contains("protected void onStop()")
            &&mainAct.contains("!isChangingConfigurations()")
            &&mainAct.contains("AppLocale.foregroundStopped(this"));
        // 1.60: لا أرقام في نصوص المعاينة حتى لا تظهر مواقيت غير
        // حقيقية في قائمة الإضافة (بلاغ Hilal: التوقيت غير صحيح)
        for(String line:defStrings.split("\n"))
            if(line.contains("name=\"preview_"))
                ok("preview no fake digits "+line.trim(),
                    !line.matches(".*[0-9\u0660-\u0669].*"));
        // 1.67: تأجيل تبديل مدخل الأيقونة ما دامت مهمة حية
        // (1.66) جعل الاسم لا يتغير عند Hilal فبقي عربيًا
        // والتطبيق إنجليزي؛ التبديل عند مغادرة الواجهة مباشرة
        // (المزامنة مؤجلة في الواجهة وحدها فلا خروج 1.59)،
        // ويُفعَّل الجديد قبل تعطيل القديم فلا أيقونتان (1.62)
        String launcherBody=appLocale.substring(
            appLocale.indexOf("private static void syncLauncher"));
        launcherBody=launcherBody.substring(0,
            launcherBody.indexOf("private static boolean isEnabled"));
        ok("launcher switch on leaving foreground",
            launcherBody.contains("if(wantOn&&!otherOn) return;")
            &&!launcherBody.contains("hasOwnTask")
            &&launcherBody.indexOf("setEnabled(pm,want")
                <launcherBody.indexOf("setEnabled(pm,other")
            &&appLocale.contains("screenInteractive(ctx)"));
        // 1.61: تغيير اللغة داخل الإعدادات يبقى فيها باللغة الجديدة
        // مع قيم النموذج غير المحفوظة، لا يخرج لواجهة التطبيق
        ok("stay in settings on language change",
            mainAct.contains("relabelSettings.run();")
            &&mainAct.contains("out.putBoolean(\"reopenSettings\",reopenSettings)"));
        // 1.63: بلا اهتزاز عند تبديل اللغة داخل الإعدادات — فيديو
        // Hilal أظهر اللوحة إطارًا بين إغلاق الإعدادات وإعادة فتحها
        // بسبب recreate. الآن التبديل في المكان نفسه: نصوص اللوحة
        // تُحدَّث بلا إعادة إنشاء، ونافذة الإعدادات تُستبدل في الدورة
        // نفسها بلا حركة نافذة، وموضع التمرير محفوظ.
        String langListener=mainAct.substring(
            mainAct.indexOf("langSp.setOnItemSelectedListener"));
        // 1.65: الاهتزاز باقٍ بعد 1.63 (بلاغ Hilal) لأن النافذة
        // كانت تُغلق وتُعاد؛ الآن النصوص تُبدَّل في مكانها والنافذة
        // لا تُغلق أصلًا عند التبديل، وعرضها ثابت فلا يتغير مقاسها
        String listenerBody=langListener.substring(0,
            langListener.indexOf("onNothingSelected"));
        ok("no flicker on language change",
            !listenerBody.contains("recreate()")
            &&!listenerBody.contains("settingsDialog.dismiss()")
            &&!listenerBody.contains("showSettings(")
            &&listenerBody.contains("applyLanguageToBoard();")
            &&listenerBody.contains("relabelSettings.run();")
            &&mainAct.contains("settingsDialog.setTitle(Lang.settingsTitle(en))")
            &&mainAct.contains("gpsNoteTv.setText(Lang.gpsNote(en))")
            &&mainAct.contains("pos.setText(Lang.save(en))")
            &&mainAct.contains("getWindow().setLayout(w,")
            &&mainAct.contains("ayahTrTv.setVisibility")
            &&mainAct.contains("prayerNameTvs[i].setText(Lang.prayerName(i,en))"));
        // 1.64: اسم الأيقونة يتبع لغة التطبيق — لغة النظام تُزامَن
        // فورًا لا مؤجلة مع المداخل، والاسم العربي صريح في values-ar،
        // وconfigChanges يمنع إعادة الإنشاء والاهتزاز (بلاغ Hilal:
        // بقيت Prayer Clock بعد التبديل إلى العربية)
        String syncBody=appLocale.substring(appLocale.indexOf("public static void sync("));
        ok("system locale sync screen off",
            syncBody.indexOf("if(screenInteractive(ctx)) return;")
                <syncBody.indexOf("syncSystemLocale(ctx,en);"));
        ok("configChanges locale",manifest.contains(
            "android:configChanges=\"locale|layoutDirection\""));
        String arStrings=Files.readString(src.resolve("res/values-ar/strings.xml"));
        ok("label ar explicit",arStrings.contains(
            "<string name=\"app_name\">ساعة الصلاه</string>"));
        // تحديث الودجت يشمل المدخلين
        ok("updateAll both providers",w.contains("PrayerWidgetEn.class"));
        // 1.69: اهتزاز/انعكاس الودجت عند تغيير اللغة (فيديو Hilal:
        // تبديل داخل الإعدادات ثم خروج للرئيسية) — مدخلا الودجت
        // يُبدَّلان فورًا ولو في الواجهة فيستقر قبل الخروج، والمؤجل
        // وحده مدخل الأيقونة، وتحديث بمحتوى مطابق لآخر مرسل لا
        // يُعاد إرساله فلا رسم متكرر يومض
        // 1.70: الاهتزاز باقٍ بعد 1.69 — تبديل مدخل الأيقونة عند
        // مغادرة الواجهة يقع على الرئيسية فيعيد المشغّل ربط
        // الودجت. كل تبديل مكوّنات ولغة نظام مؤجل حتى إطفاء
        // الشاشة (نبضة الدقيقة تطبّقه والشاشة مطفأة)، ومحتوى
        // الودجت تحديث جزئي بلا إعادة نفخ التخطيط
        ok("component sync only screen off",
            syncBody.indexOf("if(screenInteractive(ctx)) return;")
                <syncBody.indexOf("syncSystemLocale(ctx,en);")
            &&syncBody.indexOf("if(screenInteractive(ctx)) return;")
                <syncBody.indexOf("syncWidgetProviders(ctx,en);")
            &&syncBody.indexOf("if(screenInteractive(ctx)) return;")
                <syncBody.indexOf("syncLauncher(ctx,")
            &&appLocale.contains("pm.isInteractive()")
            &&!appLocale.substring(appLocale.indexOf("foregroundStopped"),
                appLocale.indexOf("public static void sync("))
                .contains("sync(ctx,lang)"));
        ok("widget content partial update",
            w.contains("partiallyUpdateAppWidget(id,rv)")
            &&w.contains("send(mgr,id,rv,true)"));
        ok("widget update dedupe",
            w.contains("lastBuiltSignature")
            &&w.contains("lastSent.get(id)")
            &&w.contains("public static synchronized void updateAll")
            &&w.contains("(next[1]-now)/60000"));
        System.out.println("WidgetPreviewTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
