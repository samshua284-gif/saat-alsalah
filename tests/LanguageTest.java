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

        // 1.22: AM/PM ظاهرة يمين التوقيت الإنجليزي صباحًا ومساءً، والعربية ص/م يساره كما هي
        eqs("en am",Lang.amPm(5,true),"AM");
        eqs("en pm",Lang.amPm(17,true),"PM");
        eqs("en midnight am",Lang.amPm(0,true),"AM");
        eqs("en noon pm",Lang.amPm(12,true),"PM");
        eqs("arabic marker",Lang.amPm(5,false),"ص");
        eqs("arabic marker pm",Lang.amPm(17,false),"م");

        // أسماء الصلوات، وأوقاتها بالإنجليزية نظام ٢٤ ساعة بصفر بادئ مع AM/PM يمينها (1.22)
        eqs("fajr en",Lang.prayerName(0,true),"Fajr");
        eqs("sunrise en",Lang.prayerName(1,true),"Sunrise");
        eqs("isha en",Lang.prayerName(5,true),"Isha");
        eqs("fmt en morning am",Lang.fmtTime(5+22/60.0,true),"05:22 AM");
        eqs("fmt en afternoon pm",Lang.fmtTime(15+12/60.0,true),"15:12 PM");
        eqs("fmt en noon pm",Lang.fmtTime(12+10/60.0,true),"12:10 PM");
        eqs("fmt en isha pm",Lang.fmtTime(18+48/60.0,true),"18:48 PM");
        eqs("fmt en midnight am",Lang.fmtTime(0+7/60.0,true),"00:07 AM");
        eqs("fmt en sunrise am",Lang.fmtTime(6+42/60.0,true),"06:42 AM");
        eqs("fmt en maghrib pm",Lang.fmtTime(17+33/60.0,true),"17:33 PM");
        is("fmt en ampm shown",Lang.fmtTime(5+22/60.0,true).contains("AM")
            &&Lang.fmtTime(17+33/60.0,true).contains("PM"),true);
        // الصلاة القادمة والودجت بالإنجليزية تحمل ٢٤ ساعة وAM/PM يمينها أيضًا
        is("next prayer en ampm",Lang.nextPrayer("Dhuhr",
            Lang.fmtTime(12+10/60.0,true),true).contains("12:10 PM"),true);
        is("widget next en ampm",Lang.widgetNext("Maghrib",
            Lang.fmtTime(17+33/60.0,true),true).contains("17:33 PM"),true);
        eqs("fmt arabic pm",Lang.fmtTime(15+12/60.0,false),"٣:١٢ م");
        eqs("fmt arabic am",Lang.fmtTime(5+22/60.0,false),"٥:٢٢ ص");
        eqs("fmt arabic noon",Lang.fmtTime(12+10/60.0,false),"١٢:١٠ م");
        eqs("fmt arabic midnight",Lang.fmtTime(0+7/60.0,false),"١٢:٠٧ ص");
        eqs("fmt arabic isha",Lang.fmtTime(18+48/60.0,false),"٦:٤٨ م");

        // 1.22: أجزاء التوقيت الإنجليزي ٢٤ ساعة بصفر بادئ وحرفه AM/PM منفصل يمينه
        // ليرسم أصغر جانبه بالأبيض الثلجي، والعربي كذلك
        eqs("parts en morning time",Lang.fmtTimeParts(5+22/60.0,true)[0],"05:22");
        eqs("parts en morning suffix",Lang.fmtTimeParts(5+22/60.0,true)[1],"AM");
        eqs("parts en evening time",Lang.fmtTimeParts(17+33/60.0,true)[0],"17:33");
        eqs("parts en evening suffix",Lang.fmtTimeParts(17+33/60.0,true)[1],"PM");
        eqs("parts arabic time",Lang.fmtTimeParts(17+33/60.0,false)[0],"٥:٣٣");
        eqs("parts arabic suffix",Lang.fmtTimeParts(17+33/60.0,false)[1],"م");
        eqs("parts arabic am suffix",Lang.fmtTimeParts(6+42/60.0,false)[1],"ص");
        // 1.14: عدّاد ساعة الودجت بأرقام لغة العرض لا لغة الهاتف
        eqs("widget clock en leading zero",Lang.clockText(5,45,true),"05:45");
        eqs("widget clock en morning leading zero",Lang.clockText(6,13,true),"06:13");
        eqs("widget clock en evening 24h leading zero",Lang.clockText(17,5,true),"17:05");
        eqs("widget clock en noon",Lang.clockText(12,10,true),"12:10");
        eqs("widget clock en midnight 24h",Lang.clockText(0,7,true),"00:07");
        eqs("widget clock ar",Lang.clockText(5,45,false),"٥:٤٥");
        eqs("widget clock ar evening 12h",Lang.clockText(17,5,false),"٥:٠٥");
        is("widget clock en no arabic digits",
            hasArabic(Lang.clockText(23,59,true)),false);
        // 1.20: التوقيت العلوي الكبير المباشر في اللوحة: إنجليزيًا
        // ٢٤ ساعة بصفر بادئ وبلا حرف، وعربيًا ١٢ ساعة مع «ص»/«م»
        eqs("panel clock en morning",Lang.panelClockParts(6,4,17,true)[0],"06:04:17");
        eqs("panel clock en morning no marker",Lang.panelClockParts(6,4,17,true)[1],"");
        eqs("panel clock en evening 24h",Lang.panelClockParts(17,5,9,true)[0],"17:05:09");
        eqs("panel clock en evening no marker",Lang.panelClockParts(17,5,9,true)[1],"");
        eqs("panel clock en midnight",Lang.panelClockParts(0,7,3,true)[0],"00:07:03");
        eqs("panel clock en noon",Lang.panelClockParts(12,10,0,true)[0],"12:10:00");
        eqs("panel clock ar morning",Lang.panelClockParts(6,4,17,false)[0],"٠٦:٠٤:١٧");
        eqs("panel clock ar morning marker",Lang.panelClockParts(6,4,17,false)[1],"ص");
        eqs("panel clock ar evening 12h",Lang.panelClockParts(17,5,9,false)[0],"٠٥:٠٥:٠٩");
        eqs("panel clock ar evening marker",Lang.panelClockParts(17,5,9,false)[1],"م");
        eqs("panel clock ar midnight",Lang.panelClockParts(0,7,3,false)[0],"١٢:٠٧:٠٣");
        eqs("panel clock ar midnight marker",Lang.panelClockParts(0,7,3,false)[1],"ص");
        eqs("panel clock ar noon",Lang.panelClockParts(12,10,0,false)[0],"١٢:١٠:٠٠");
        eqs("panel clock ar noon marker",Lang.panelClockParts(12,10,0,false)[1],"م");

        // التواريخ: هجري بأسماء منقولة وAH، وميلادي كامل بالإنجليزية
        Calendar cal=Calendar.getInstance();
        cal.set(2026,11,15,5,26,0);
        String hijriEn=Lang.hijri(cal,true);
        is("hijri en rajab ah",hijriEn.contains("Rajab")&&hijriEn.endsWith(" AH"),true);
        is("hijri en no arabic",hasArabic(hijriEn),false);
        is("hijri ar",Lang.hijri(cal,false).contains("رجب"),true);
        eqs("gregorian en",Lang.gregorian(cal,true),"Tuesday, 15 December 2026");
        is("gregorian ar",Lang.gregorian(cal,false).contains("ديسمبر"),true);

        // 1.23: في العربية كل الأرقام الظاهرة عربية ٠١٢٣٤٥٦٧٨٩:
        // عدّاد الودجت وتواقيته والقادمة والمتبقي، ولوحة التطبيق
        // العلوي والهجري والميلادي وصفوف الصلوات والقادمة والمتبقي.
        // لا رقم إنجليزي باقٍ إلا حروف كـGPS، والإنجليزية بأرقامها.
        eqs("hijri ar digits",Lang.hijri(cal,false),"٦ رجب ١٤٤٨ هـ");
        eqs("gregorian ar digits",Lang.gregorian(cal,false),
            "الثلاثاء ١٥ ديسمبر ٢٠٢٦");
        eqs("remaining ar digits",Lang.remaining((5*3600+28*60)*1000L,false),
            "٥ ساعة و٢٨ دقيقة");
        eqs("remaining ar min sec",Lang.remaining(125000,false),
            "٢ دقيقة و٥ ثانية");
        eqs("remaining ar sec",Lang.remaining(5000,false),"٥ ثانية");
        eqs("next prayer ar digits",Lang.nextPrayer("الظهر",
            Lang.fmtTime(12+10/60.0,false),false),"الصلاة القادمة: الظهر  ١٢:١٠ م");
        eqs("widget next ar digits",Lang.widgetNext("الظهر",
            Lang.fmtTime(12+10/60.0,false),false),"القادمة: الظهر  ١٢:١٠ م");
        eqs("remaining label ar digits",Lang.remainingLabel(
            Lang.remaining((5*3600+28*60)*1000L,false),false),
            "المتبقي لها: ٥ ساعة و٢٨ دقيقة");
        eqs("widget remaining ar digits",Lang.widgetRemaining(
            Lang.remaining((5*3600+28*60)*1000L,false),false),
            "المتبقي: ٥ ساعة و٢٨ دقيقة");
        eqs("volume ar digits",Lang.volumeLabel(54,false),
            "حجم صوت الأذان: ٥٤٪");
        eqs("digits helper all",Lang.digits("0123456789",false),
            "٠١٢٣٤٥٦٧٨٩");
        eqs("digits helper en kept",Lang.digits("0123456789",true),
            "0123456789");
        eqs("city ar gps kept",Lang.city("أدم (GPS)",false),"أدم (GPS)");
        String[] arShown={
            Lang.clockText(6,41,false),Lang.fmtTime(5+22/60.0,false),
            Lang.fmtTime(18+48/60.0,false),
            Lang.widgetNext("الظهر",Lang.fmtTime(12+10/60.0,false),false),
            Lang.widgetRemaining(Lang.remaining(3600000,false),false),
            Lang.hijri(cal,false)+" · "+Lang.city("أدم (GPS)",false),
            Lang.panelClockParts(6,41,27,false)[0],
            Lang.gregorian(cal,false),
            Lang.nextPrayer("الظهر",Lang.fmtTime(12+10/60.0,false),false),
            Lang.remainingLabel(Lang.remaining(3600000,false),false),
            Lang.volumeLabel(80,false),Lang.methodName(0,false),
            Lang.fixToast(false,22.3833,57.5333,false)};
        for(int i=0;i<arShown.length;i++)
            is("ar shown "+i+" no english digit",
                arShown[i].matches(".*[0-9].*"),false);
        is("en digits kept",Lang.fmtTime(15+12/60.0,true).equals("15:12 PM")
            &&Lang.hijri(cal,true).contains("1448")
            &&Lang.gregorian(cal,true).contains("2026"),true);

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
        // 1.65: «ولاية أدم (GPS)» من الترميز العكسي بقيت عربية في
        // الودجت الإنجليزي (لقطة Hilal) — البادئة تُترجم مع مدينتها
        eqs("wilayat adam en",Lang.city("ولاية أدم (GPS)",true),"Wilayat Adam (GPS)");
        eqs("wilayat adam ar kept",Lang.city("ولاية أدم (GPS)",false),"ولاية أدم (GPS)");
        eqs("wilayat adam back ar",Lang.city("Wilayat Adam (GPS)",false),"ولاية أدم (GPS)");
        eqs("adam back ar",Lang.city("Adam (GPS)",false),"أدم (GPS)");
        eqs("near back ar",Lang.city("Near Nizwa (GPS)",false),"قرب نزوى (GPS)");
        eqs("gov en",Lang.city("محافظة الداخلية",true),"Al Dakhiliyah Governorate");
        eqs("gov back ar",Lang.city("Al Dakhiliyah Governorate",false),"محافظة الداخلية");
        eqs("wilayat gov en",Lang.city("ولاية أدم، محافظة الداخلية (GPS)",true),
            "Wilayat Adam, Al Dakhiliyah Governorate (GPS)");
        eqs("wilayat unknown kept",Lang.city("ولاية مجهولة (GPS)",true),
            "ولاية مجهولة (GPS)");
        is("wilayat en no arabic",hasArabic(Lang.city("ولاية أدم (GPS)",true)),false);
        is("all towns translated",CityName.TOWNS_EN.length==46
            &&java.util.Arrays.stream(CityName.TOWNS_EN).noneMatch(LanguageTest::hasArabic),true);

        // كل نص إنجليزي في Lang بلا حرف عربي (عدا الآية وترجمتها جانبها)
        String[] enTexts={
            Lang.appName(true),Lang.settingsBtn(true),Lang.adhanBtn(true,true),
            Lang.adhanBtn(false,true),Lang.sampleBtn(true,true),Lang.sampleBtn(false,true),
            Lang.sampleTitle(true),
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
        is("arabic kept",Lang.appName(false).equals("ساعة الصلاه")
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
        is("widget direction",widget.contains("rv.setInt(R.id.wRoot,\"setLayoutDirection\",en?0:1);"),true);
        // 1.43: فراغ سطر بعد عدّاد التوقيت الإنجليزي وحده
        // كالظاهر في العربي، وبقية الأسطر كما هي
        is("english clock line gap 1.43",widget.contains(
            "rv.setViewPadding(R.id.wHijri,0,clockGapPx,0,0);")
            &&widget.contains("WidgetSize.EN_CLOCK_GAP"),true);
        // 1.44: «المتبقي» أكثر شفافية في مستطيل شفاف بحواف
        // صغيرة جدًا (3dp) لا يزاحم الأسطر المجاورة ولا يقصّها
        is("countdown rectangle padding 1.44",widget.contains(
            "rv.setViewPadding(R.id.wCountdown,rectHPad,rectVPad,rectHPad,rectVPad);")
            &&widget.contains("WidgetSize.COUNTDOWN_RECT_HPAD")
            &&widget.contains("WidgetSize.COUNTDOWN_RECT_VPAD"),true);
        String countdownBg=Files.readString(Path.of(
            base+"/res/drawable/widget_countdown_bg.xml"));
        is("countdown rectangle transparent tiny corners 1.44",
            countdownBg.contains("#2EFFFFFF")
            &&countdownBg.contains("#59FFFFFF")
            &&countdownBg.contains("android:radius=\"3dp\""),true);
        // 1.48: فراغا الودجت العربي متوازنان بصريًا برفع
        // المحتوى قليلًا عن مناصفة 1.47 وآخر سطر كامل
        is("arabic widget gaps balanced 1.48",widget.contains(
            "WidgetSize.rootPaddingDp(size,en)")
            &&widget.contains("rv.setViewPadding(R.id.wRoot,"),true);
        // 1.22: صف العدّاد باتجاه لغة العرض فتقع AM/PM يمين
        // العدّاد الإنجليزي (LTR) و«ص»/«م» يسار العربي (RTL)،
        // والعدّاد قبل الحرف في التخطيطات الثلاثة
        is("ampm right of english clock",widget.contains(
            "rv.setInt(R.id.wClockRow,\"setLayoutDirection\",en?0:1);"),true);
        for(String name:new String[]{"widget.xml","widget_medium.xml","widget_small.xml"}){
            String layout=Files.readString(Path.of(base+"/res/layout/"+name));
            is(name+" clock row id",layout.contains("@+id/wClockRow"),true);
            is(name+" clock before marker rtl",layout.indexOf("@+id/wClock\"")
                <layout.indexOf("@+id/wAmPm")
                &&layout.contains("android:layoutDirection=\"rtl\""),true);
            // 1.14: لا TextClock يأخذ أرقام لغة الهاتف
            is(name+" no textclock",layout.contains("TextClock"),false);
            // 1.25: كل المعلومات في كل تخطيط: الهجري والمدينة
            // والقادمة والمتبقي وتواقيت الصلوات كلها
            for(String id:new String[]{"wClock","wAmPm","wHijri","wNext","wCountdown","wTimes"})
                is(name+" has "+id,layout.contains("@+id/"+id),true);
            // 1.44: مستطيل «المتبقي» الشفاف في كل تخطيط،
            // نصه أكثر شفافية وسطر واحد بلا قص
            is(name+" countdown rectangle 1.44",layout.contains(
                "android:background=\"@drawable/widget_countdown_bg\"")
                &&layout.contains("android:textColor=\"#D9FFD9A0\"")
                &&layout.contains("android:gravity=\"center\""),true);
            // 1.29: حدّ أسطر التواقيت ستة في كل تخطيط، فلا تُقصّ
            // المغرب والعشاء في الكبير الإنجليزي (ثلاثة أسطر)
            is(name+" times maxlines 6",layout.contains(
                "android:maxLines=\"6\""),true);
            // 1.32 بطلب Hilal: محتوى الودجت يرتفع قليلًا جدًا
            // في كل الأحجام — حشو علوي أصغر من السفلي
            java.util.regex.Matcher pm=java.util.regex.Pattern.compile(
                "paddingTop=\"(\\d+)dp\".*?paddingBottom=\"(\\d+)dp\"",
                java.util.regex.Pattern.DOTALL).matcher(layout);
            is(name+" content raised slightly 1.32",pm.find()
                &&Integer.parseInt(pm.group(1))<Integer.parseInt(pm.group(2)),true);
        }
        // 1.32 بطلب Hilal: أسفل اللوحة «التطبيقات المصغرة» لا
        // «الأدوات»، والإنجليزية مقابلها Widgets
        is("footer mini apps ar",Lang.footer(false).contains("«التطبيقات المصغرة»")
            &&!Lang.footer(false).contains("الأدوات"),true);
        is("footer widgets en",Lang.footer(true).contains("“Widgets”")
            &&Lang.footer(true).contains("Prayer Clock"),true);
        // 1.32: ملاءمة الودجت تحسب حجم خط نظام الهاتف
        is("widget fontscale fit",widget.contains("fontScale")
            &&widget.contains("Math.round(w/fontScale)"),true);
        is("widget clock written",widget.contains(
            "rv.setTextViewText(R.id.wClock,Lang.clockText("),true);
        // 1.22: حرف الودجت ظاهر دائمًا: AM/PM يمين العدّاد بالإنجليزية و«ص»/«م» يساره
        // بالعربية، ولوحة التوقيت ترسم الحرف أصغر جانبه بالأبيض الثلجي
        is("widget marker visible",widget.contains(
            "rv.setViewVisibility(R.id.wAmPm,View.VISIBLE);"),true);
        // 1.25: لا سطر يُخفى في أي حجم، لا المتبقي ولا حرف AM/PM
        is("widget marker not gone",widget.contains("R.id.wAmPm,View.GONE"),false);
        is("panel small ampm",main.contains("new RelativeSizeSpan(0.55f)")
            &&main.contains("Lang.fmtTimeParts(hours,en)"),true);
        is("panel time single line",main.contains("timeTvs[i].setSingleLine(true);"),true);
        // 1.20: اللوحة تستعمل أجزاء التوقيت العلوي، سطرًا واحدًا
        // بتصغير تلقائي فلا يُقصّ الحرف العربي
        is("panel clock parts used",main.contains("Lang.panelClockParts(")
            &&main.contains("clockTv.setText(panelClockText(cal));"),true);
        is("panel clock single line autosize",main.contains("clockTv.setSingleLine(true);")
            &&main.contains("28,48,1,TypedValue.COMPLEX_UNIT_SP"),true);
        // 1.35: شاشة التوقيت العلوي أصغر بعض الشيء (48 بدل 58) باللغتين
        is("panel clock smaller",main.contains("clockTv=led(48);")
            &&!main.contains("clockTv=led(58);"),true);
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
        // 1.39: شاشة التوقيت العلوي بالكحلي الغامق وشاشة الهجري بالأبيض
        // الثلجي في كل السمات (خلفية الشاشتين فقط بعد حلقة ألوان السمة)،
        // وحرف «ص»/«م» مرفوع قليلًا ليوازي التوقيت وأبيض ثلجي ليظهر
        // على الشاشة الكحلية الغامقة
        is("panel clock screen dark navy",main.contains("CLOCK_DARK_NAVY=0xFF0B1D3A")
            &&main.contains("bg.setColor(CLOCK_DARK_NAVY)")
            &&!main.contains("CLOCK_LIGHT_BROWN"),true);
        is("hijri screen snow white",main.contains("bg.setColor(SNOW_WHITE)"),true);
        // 1.38/1.39: أرقام الساعة زرقاء فاتحة مزاحة قليلًا لليسار،
        // وأرقام التاريخ ذهبية CD9C20 كصورة Hilal، وخلفية التاريخ
        // كما هي
        is("panel clock light blue centered",main.contains("CLOCK_LIGHT_BLUE=0xFFADD8E6")
            &&main.contains("clockTv.setBackground(bg); clockTv.setTextColor(CLOCK_LIGHT_BLUE);")
            &&main.contains("clockTv.setGravity(Gravity.CENTER);")
            &&main.contains("clockTv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);")
            &&main.contains("clockTv.setPadding(dp(8),dp(4),dp(40),dp(4));")
            &&!main.contains("CLOCK_YELLOW"),true);
        is("hijri digits gold cd9c20",main.contains("HIJRI_GOLD=0xFFCD9C20")
            &&main.contains(
            "hijriTv.setBackground(bg); hijriTv.setTextColor(HIJRI_GOLD);")
            &&!main.contains("HIJRI_BROWN"),true);
        is("marker snow white on dark navy screen",
            main.indexOf("new ForegroundColorSpan(SNOW_WHITE),p[0].length()+1")
                !=main.lastIndexOf(
                    "new ForegroundColorSpan(SNOW_WHITE),p[0].length()+1")
            &&!main.contains("MARKER_DARK_BROWN"),true);
        is("marker raised",main.contains("new RaiseSpan()")
            &&main.contains("p.baselineShift-=(int)(p.getTextSize()*0.22f)"),true);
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
        // 1.58: الاسم تحت الأيقونة بلغة التطبيق
        is("launcher label follows app language",enStrings.contains(">Prayer Clock<")
            &&Files.readString(Path.of(base+"/res/values/strings.xml"))
                .contains(">ساعة الصلاه<"),true);
        // 1.28: سطر تواقيت الودجت وحدات لا تنفصل باللغتين:
        // لا مسافة عادية داخل وحدة الصلاة، والكسر بين الوحدات فقط،
        // فلا ينزل حرف «م» بجانب العصر سطرًا وحده (لقطة Hilal)
        double[] day={5.37,6.7,12.17,15.2,17.55,18.8};
        String arLine=Lang.timesLine(day,false);
        String enLine=Lang.timesLine(day,true);
        is("times line ar asr unit",arLine.contains(
            "العصر\u00A0٣:١٢\u00A0م"),true);
        is("times line en asr unit",enLine.contains(
            "Asr\u00A015:12\u00A0PM"),true);
        is("times line six units both",
            arLine.split("   ").length==6&&enLine.split("   ").length==6,true);
        boolean noBreakInside=true;
        for(String u:arLine.split("   ")) if(u.contains(" ")) noBreakInside=false;
        for(String u:enLine.split("   ")) if(u.contains(" ")) noBreakInside=false;
        is("times line no break inside unit",noBreakInside,true);
        is("widget uses times line",widget.contains(
            "rv.setTextViewText(R.id.wTimes,Lang.timesLine(t,en));"),true);
        System.out.println("LanguageTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
