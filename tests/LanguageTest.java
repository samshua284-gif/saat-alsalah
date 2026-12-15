import com.saat.alsalah.*;
import java.nio.file.*;
import java.util.Calendar;
import java.util.regex.*;
public class LanguageTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void eqs(String name,String got,String want){
        if(want.equals(got)){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static boolean hasArabic(String s){
        for(char c:s.toCharArray()) if(c>='\u0600'&&c<='\u06FF') return true;
        return false;
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        // الخيار محفوظ: عربي افتراضيًا وإنجليزي عند اختياره، وباطل يعود عربيًا
        is("ar default",Lang.clamp(0)==Lang.AR&&!Lang.isEn(0),true);
        is("en chosen",Lang.clamp(1)==Lang.EN&&Lang.isEn(1),true);
        is("invalid arabic",Lang.clamp(9)==Lang.AR,true);
        String prefs=Files.readString(Path.of(base+"/java/com/saat/alsalah/Prefs.java"));
        is("prefs loads lang",prefs.contains("lang=Lang.clamp(sp.getInt(\"lang\",Lang.AR));"),true);
        is("prefs saves lang",prefs.contains(".putInt(\"lang\",Lang.clamp(lang))"),true);

        // 1.17: الإنجليزية ٢٤ ساعة بلا AM/PM، والعربية ص/م كما هي
        eqs("en no am",Lang.amPm(5,true),"");
        eqs("en no pm",Lang.amPm(17,true),"");
        eqs("en midnight no marker",Lang.amPm(0,true),"");
        eqs("en noon no marker",Lang.amPm(12,true),"");
        eqs("arabic marker",Lang.amPm(5,false),"ص");
        eqs("arabic marker pm",Lang.amPm(17,false),"م");

        // أسماء الصلوات، وأوقاتها بالإنجليزية ٢٤ ساعة (1.17)
        eqs("fajr en",Lang.prayerName(0,true),"Fajr");
        eqs("sunrise en",Lang.prayerName(1,true),"Sunrise");
        eqs("isha en",Lang.prayerName(5,true),"Isha");
        eqs("fmt en morning 24h",Lang.fmtTime(5+22/60.0,true),"05:22");
        eqs("fmt en afternoon 24h",Lang.fmtTime(15+12/60.0,true),"15:12");
        eqs("fmt en noon 24h",Lang.fmtTime(12+10/60.0,true),"12:10");
        eqs("fmt en isha 24h",Lang.fmtTime(18+48/60.0,true),"18:48");
        eqs("fmt en midnight 24h",Lang.fmtTime(0+7/60.0,true),"00:07");
        eqs("fmt en sunrise leading zero",Lang.fmtTime(6+42/60.0,true),"06:42");
        eqs("fmt en maghrib 24h",Lang.fmtTime(17+33/60.0,true),"17:33");
        is("fmt en no ampm",Lang.fmtTime(17+33/60.0,true).contains("AM")
            ||Lang.fmtTime(17+33/60.0,true).contains("PM"),false);
        eqs("fmt arabic pm",Lang.fmtTime(15+12/60.0,false),"3:12 م");
        eqs("fmt arabic am",Lang.fmtTime(5+22/60.0,false),"5:22 ص");
        eqs("fmt arabic noon",Lang.fmtTime(12+10/60.0,false),"12:10 م");
        eqs("fmt arabic midnight",Lang.fmtTime(0+7/60.0,false),"12:07 ص");
        eqs("fmt arabic isha",Lang.fmtTime(18+48/60.0,false),"6:48 م");

        // 1.17: أجزاء التوقيت الإنجليزي ٢٤ ساعة وحرفه فارغ،
        // والعربي حرفُه منفصل ليرسم أصغر جانبه على سطر واحد
        eqs("parts en morning time",Lang.fmtTimeParts(5+22/60.0,true)[0],"05:22");
        eqs("parts en morning suffix",Lang.fmtTimeParts(5+22/60.0,true)[1],"");
        eqs("parts en evening time",Lang.fmtTimeParts(17+33/60.0,true)[0],"17:33");
        eqs("parts en evening suffix",Lang.fmtTimeParts(17+33/60.0,true)[1],"");
        eqs("parts arabic time",Lang.fmtTimeParts(17+33/60.0,false)[0],"5:33");
        eqs("parts arabic suffix",Lang.fmtTimeParts(17+33/60.0,false)[1],"م");
        eqs("parts arabic am suffix",Lang.fmtTimeParts(6+42/60.0,false)[1],"ص");
        // 1.14: عدّاد ساعة الودجت بأرقام لغة العرض لا لغة الهاتف
        eqs("widget clock en",Lang.clockText(5,45,true),"05:45");
        eqs("widget clock en leading zero",Lang.clockText(6,4,true),"06:04");
        eqs("widget clock en evening 24h",Lang.clockText(17,5,true),"17:05");
        eqs("widget clock en noon",Lang.clockText(12,10,true),"12:10");
        eqs("widget clock en midnight 24h",Lang.clockText(0,7,true),"00:07");
        eqs("widget clock ar",Lang.clockText(5,45,false),"٥:٤٥");
        eqs("widget clock ar evening 12h",Lang.clockText(17,5,false),"٥:٠٥");
        is("widget clock en no arabic digits",
            hasArabic(Lang.clockText(23,59,true)),false);

        // التواريخ: هجري بأسماء منقولة وAH، وميلادي كامل بالإنجليزية
        Calendar cal=Calendar.getInstance();
        cal.set(2026,11,15,5,26,0);
        String hijriEn=Lang.hijri(cal,true);
        is("hijri en rajab ah",hijriEn.contains("Rajab")&&hijriEn.endsWith(" AH"),true);
        is("hijri en no arabic",hasArabic(hijriEn),false);
        is("hijri ar",Lang.hijri(cal,false).contains("رجب"),true);
        eqs("gregorian en",Lang.gregorian(cal,true),"Tuesday, 15 December 2026");
        is("gregorian ar",Lang.gregorian(cal,false).contains("ديسمبر"),true);

        // المتبقي بالإنجليزية بلا عربي
        eqs("remaining en",Lang.remaining((6*3600+43*60)*1000L,true),"6 h 43 min");
        is("remaining en no arabic",
            hasArabic(Lang.remaining(125000,true))||hasArabic(Lang.remaining(5000,true)),false);

        // المدينة: المعروفة تُترجم، وقرب/موقعي بصيغتهما، والمجهولة تبقى كما هي
        eqs("adam en",Lang.city("أدم",true),"Adam");
        eqs("adam gps en",Lang.city("أدم (GPS)",true),"Adam (GPS)");
        eqs("near en",Lang.city("قرب نزوى (GPS)",true),"Near Nizwa (GPS)");
        eqs("my location en",Lang.city("موقعي (GPS)",true),"My location (GPS)");
        eqs("manual en",Lang.city("موقعي",true),"My location");
        eqs("unknown kept",Lang.city("قرية مجهولة (GPS)",true),"قرية مجهولة (GPS)");
        eqs("arabic unchanged",Lang.city("أدم (GPS)",false),"أدم (GPS)");
        is("all towns translated",CityName.TOWNS_EN.length==46
            &&java.util.Arrays.stream(CityName.TOWNS_EN).noneMatch(LanguageTest::hasArabic),true);

        // كل نص إنجليزي في Lang بلا حرف عربي (عدا الآية وترجمتها جانبها)
        String[] enTexts={
            Lang.appName(true),Lang.settingsBtn(true),Lang.adhanBtn(true,true),
            Lang.adhanBtn(false,true),Lang.sampleBtn(true,true),Lang.sampleBtn(false,true),
            Lang.sampleTitle(true),Lang.footer(true),
            Lang.nextPrayer("Dhuhr","12:10",true),
            Lang.remainingLabel("6 h 43 min",true),
            Lang.widgetNext("Dhuhr","12:10",true),
            Lang.widgetRemaining("6 h 43 min",true),
            Lang.adhanOnToast(true),Lang.adhanOffToast(true),
            Lang.settingsTitle(true),Lang.latHint(true),Lang.lngHint(true),
            Lang.gpsBtn(true,true),Lang.gpsBtn(false,true),Lang.gpsNote(true),
            Lang.autoLoc(true),Lang.autoLocNote(true),Lang.volumeLabel(80,true),
            Lang.volumeNote(true),Lang.manualCoords(true),Lang.methodLabel(true),
            Lang.asrLabel(true),Lang.asrOptions(true)[0],Lang.asrOptions(true)[1],
            Lang.save(true),Lang.cancel(true),Lang.ok(true),Lang.checkCoords(true),
            Lang.autoLocOffToast(true),Lang.bgTitle(true),Lang.bgMsg(true),
            Lang.requestPerm(true),Lang.notNow(true),Lang.autoLocOnToast(true),
            Lang.locPermDeniedTitle(true),Lang.autoLocDeniedMsg(true),
            Lang.autoLocBgToast(true),Lang.autoLocFgToast(true),Lang.locDeniedMsg(true),
            Lang.locOffTitle(true),Lang.locOffMsg(true),Lang.openLocSettings(true),
            Lang.locating(true),Lang.noLocPermToast(true),Lang.locFailTitle(true),
            Lang.locFailMsg(true),Lang.fixToast(false,22.3833,57.5333,true),
            Lang.fixToast(true,22.3833,57.5333,true),
            Lang.adhanChannel(true),Lang.adhanChannelDesc(true),
            Lang.adhanSoundChannel(true),Lang.stopAdhan(true),
            Lang.prayerTimeTitle(2,true),Lang.defaultTitle(true),
            Lang.ayahTranslation(true)};
        for(int i=0;i<enTexts.length;i++)
            is("en text "+i+" no arabic",hasArabic(enTexts[i]),false);
        for(int i=0;i<6;i++)
            is("method "+i+" en no arabic",hasArabic(Lang.methodName(i,true)),false);
        // والعربية باقية كما كانت في العربية
        is("arabic kept",Lang.appName(false).equals("ساعة الصلاة")
            &&Lang.settingsBtn(false).contains("الإعدادات"),true);

        // لا نص عربي مكتوب مباشرة في الشاشات والودجت والإشعارات إلا الآية
        // واسم «موقعي» المحفوظ قانونيًا (يُترجم عند العرض)
        for(String f:new String[]{"MainActivity","PrayerWidget","AdhanService","AlarmReceiver"}){
            String src=Files.readString(Path.of(
                base+"/java/com/saat/alsalah/"+f+".java"));
            Matcher m=Pattern.compile("\"([^\"]*)\"").matcher(src);
            boolean clean=true;
            while(m.find()){
                String lit=m.group(1);
                if(hasArabic(lit)&&!lit.contains("الصَّلَاة")&&!lit.equals("موقعي"))
                    clean=false;
            }
            is(f+" no hardcoded arabic",clean,true);
        }

        // خيار اللغة في الإعدادات يطبق فورًا على التطبيق والودجت
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("language spinner",main.contains("Lang.languageOptions()")
            &&main.contains("label(Lang.languageLabel())"),true);
        is("language applies",main.contains("prefs.lang=Lang.clamp(pos); prefs.save();")
            &&main.contains("PrayerWidget.updateAll(MainActivity.this);"),true);
        is("ltr in english",main.contains("en?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL"),true);
        is("ayah translation shown",main.contains("Lang.ayahTranslation(true)"),true);
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget english",widget.contains("boolean en=Lang.isEn(p.lang);")
            &&widget.contains("Lang.widgetNext(")&&widget.contains("Lang.amPm("),true);
        is("widget direction",widget.contains("rv.setInt(R.id.wRoot,\"setLayoutDirection\",en?0:1);")
            &&widget.contains("rv.setInt(R.id.wClockRow,\"setLayoutDirection\",en?0:1);"),true);
        for(String name:new String[]{"widget.xml","widget_medium.xml","widget_small.xml"}){
            String layout=Files.readString(Path.of(base+"/res/layout/"+name));
            is(name+" clock row id",layout.contains("@+id/wClockRow"),true);
            // 1.14: لا TextClock يأخذ أرقام لغة الهاتف
            is(name+" no textclock",layout.contains("TextClock"),false);
        }
        is("widget clock written",widget.contains(
            "rv.setTextViewText(R.id.wClock,Lang.clockText("),true);
        // 1.17: حرف الودجت يختفي في الإنجليزية (٢٤ ساعة بلا AM/PM)
        // ويظهر في العربية، ولوحة التوقيت ترسم الحرف العربي أصغر جانبه
        is("widget marker hidden en",widget.contains(
            "rv.setViewVisibility(R.id.wAmPm,en?View.GONE:View.VISIBLE);"),true);
        is("panel small ampm",main.contains("new RelativeSizeSpan(0.55f)")
            &&main.contains("Lang.fmtTimeParts(hours,en)"),true);
        is("panel time single line",main.contains("timeTvs[i].setSingleLine(true);"),true);
        // 1.18: اسم الصلاة سطر واحد بتصغير تلقائي فلا يلتف Maghrib
        is("prayer name single line",main.contains("ar.setSingleLine(true);")
            &&main.contains("14,22,1,TypedValue.COMPLEX_UNIT_SP"),true);
        is("other name single line",main.contains("other.setSingleLine(true);"),true);
        // 1.15/1.16: عدّاد توقيت الصلوات أصغر في اللغتين وحرف
        // الصباح/المساء أبيض ثلجي كامل بلا قص: حجم 24 وتصغير تلقائي
        // وعمود أوسع، والصلاة القادمة بالتوقيت العربي نفسه
        is("panel time smaller both",main.contains("timeTvs[i]=led(24);"),true);
        is("panel time autosize",main.contains(
            "setAutoSizeTextTypeUniformWithConfiguration("),true);
        is("panel time column wider",main.contains(
            "row.addView(timeTvs[i],new LinearLayout.LayoutParams(0,-2,1.55f));"),true);
        is("next prayer arabic time",main.contains(
            "Lang.nextPrayer(Lang.prayerName(idx,en),Lang.fmtTime(nh,en),en)"),true);
        // 1.16: كتابة الإعدادات بالأصفر بدل البني الفاتح: العناوين
        // والنصوص التوضيحية الثلاثة، ولا بني باقيًا في حوار الإعدادات
        is("settings yellow",main.contains("SETTINGS_YELLOW=\"#FFD400\"")
            &&main.contains("text(s,15,SETTINGS_YELLOW,true)")
            &&main.contains("text(Lang.gpsNote(en),13,SETTINGS_YELLOW,false)")
            &&main.contains("text(Lang.autoLocNote(en),13,SETTINGS_YELLOW,false)")
            &&main.contains("text(Lang.volumeNote(en),13,SETTINGS_YELLOW,false)"),true);
        String settings=main.substring(main.indexOf("private void showSettings()"),
            main.indexOf("// ---- تحديد الموقع GPS"));
        is("settings no light brown",settings.contains("#7A4A16")
            ||settings.contains("#4A2E14"),false);
        is("ampm snow white",main.contains("SNOW_WHITE=0xFFFFFAFA")
            &&main.contains("new ForegroundColorSpan(SNOW_WHITE)"),true);
        // 1.15: عدّاد ساعة الودجت يُضبط حجمه صراحة كل تحديث، أصغر إنجليزيًا
        is("widget clock size set",widget.contains(
            "rv.setTextViewTextSize(R.id.wClock,TypedValue.COMPLEX_UNIT_SP,")
            &&widget.contains("WidgetSize.clockSp(size,en)"),true);
        is("widget ampm size set",widget.contains(
            "rv.setTextViewTextSize(R.id.wAmPm,TypedValue.COMPLEX_UNIT_SP,")
            &&widget.contains("WidgetSize.amPmSp(size,en)"),true);
        is("widget clock en smaller all sizes",
            WidgetSize.clockSp(WidgetSize.LARGE,true)<WidgetSize.clockSp(WidgetSize.LARGE,false)
            &&WidgetSize.clockSp(WidgetSize.MEDIUM,true)<WidgetSize.clockSp(WidgetSize.MEDIUM,false)
            &&WidgetSize.clockSp(WidgetSize.SMALL,true)<WidgetSize.clockSp(WidgetSize.SMALL,false),true);
        String enStrings=Files.readString(Path.of(base+"/res/values-en/strings.xml"));
        is("english app name",enStrings.contains("Prayer Clock"),true);
        System.out.println("LanguageTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
