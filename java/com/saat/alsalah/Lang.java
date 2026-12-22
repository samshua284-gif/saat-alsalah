package com.saat.alsalah;
import java.util.Calendar;
import java.util.Locale;

/** لغة التطبيق: العربية جانب الإنجليزية، خيار محفوظ في الإعدادات.
 *  كل نصوص التطبيق والإشعارات والودجت هنا باللغتين، نقي بلا أندرويد
 *  ليُختبر اكتمال الترجمة على المضيف. الآية تبقى عربية في اللغتين
 *  مع ترجمة معناها في الإنجليزية، واسم مدينة لا نعرف إنجليزيته يبقى كما هو. */
public final class Lang {
    public static final int AR=0, EN=1;
    private Lang(){}
    public static int clamp(int i){ return i==EN?EN:AR; }
    public static boolean isEn(int i){ return clamp(i)==EN; }
    /** أرقام عربية ٠١٢٣٤٥٦٧٨٩ في العربية (1.23 بطلب Hilal):
     *  كل رقم ظاهر في الودجت واللوحة والهجري والميلادي والمتبقي،
     *  والإنجليزية بأرقامها كما هي. حروف كـGPS تبقى كما هي. */
    public static String digits(String s,boolean en){
        if(en||s==null) return s;
        StringBuilder sb=new StringBuilder(s.length());
        for(char c:s.toCharArray())
            sb.append(c>='0'&&c<='9'?(char)('٠'+c-'0'):c);
        return sb.toString(); }

    public static final String AYAH="﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾";
    public static String ayahTranslation(boolean en){
        return en?"“Indeed, prayer has been decreed upon the believers "
            +"at specified times.” (Qur'an 4:103)":"";
    }
    public static String appName(boolean en){ return en?"Prayer Clock":"ساعة الصلاه"; }
    public static String settingsBtn(boolean en){
        return en?"⚙ Settings & Location":"⚙ الإعدادات والموقع"; }
    public static String adhanBtn(boolean on,boolean en){
        return en?(on?"🔔 Adhan alert: On":"🔕 Adhan alert: Off")
                 :(on?"🔔 تنبيه الأذان: يعمل":"🔕 تنبيه الأذان: متوقف"); }
    public static String sampleBtn(boolean playing,boolean en){
        return en?(playing?"⏹ Stop Adhan":"▶ Hear Adhan Sample")
                 :(playing?"⏹ إيقاف الأذان":"▶ سماع نموذج الأذان"); }
    public static String sampleTitle(boolean en){
        return en?"Adhan Sample":"نموذج الأذان"; }
    public static String footer(boolean en){
        return en?"Prayer times are calculated astronomically on your phone, "
            +"offline. Add the widget from the home screen: long-press an empty "
            +"space, then “Widgets”, then “Prayer Clock”."
            :"المواقيت محسوبة فلكيًا داخل هاتفك دون اتصال. "
            +"أضف الودجت من الشاشة الرئيسية: اضغط مطولًا على فراغ فيها ثم «التطبيقات المصغرة» ثم «ساعة الصلاه»."; }
    public static String nextPrayer(String name,String time,boolean en){
        return en?"Next prayer: "+name+"  "+time
                 :"الصلاة القادمة: "+name+"  "+digits(time,false); }
    public static String remainingLabel(String rem,boolean en){
        return en?"Time remaining: "+rem:"المتبقي لها: "+digits(rem,false); }
    public static String widgetNext(String name,String time,boolean en){
        return en?"Next: "+name+"  "+time:"القادمة: "+name+"  "+digits(time,false); }
    public static String widgetRemaining(String rem,boolean en){
        return en?"Remaining: "+rem:"المتبقي: "+digits(rem,false); }
    public static String adhanOnToast(boolean en){
        return en?"The adhan will sound at each prayer time"
                 :"سيُرفع الأذان بصوته عند دخول وقت كل صلاة"; }
    public static String adhanOffToast(boolean en){
        return en?"Adhan alert turned off":"توقف تنبيه الأذان"; }

    // ---- الإعدادات ----
    public static String settingsTitle(boolean en){
        return en?"Settings & Location":"الإعدادات والموقع"; }
    public static String languageLabel(){ return "اللغة / Language"; }
    public static String[] languageOptions(){ return new String[]{"العربية","English"}; }
    public static String latHint(boolean en){ return en?"Latitude":"خط العرض"; }
    public static String lngHint(boolean en){ return en?"Longitude":"خط الطول"; }
    public static String gpsBtn(boolean locating,boolean en){
        return en?(locating?"Locating you…":"📍 Locate Me (GPS)")
                 :(locating?"جارٍ تحديد موقعك…":"📍 تحديد موقعي GPS"); }
    public static String gpsNote(boolean en){
        return en?"Captures your coordinates once and saves them, then calculates "
            +"your area's prayer times offline. No continuous tracking."
            :"يلتقط إحداثياتك مرة واحدة ويحفظها، ثم يحسب مواقيت منطقتك دون اتصال. لا تتبع مستمر."; }
    public static String autoLoc(boolean en){
        return en?"Update automatically when I move":"تحديث تلقائي عند الانتقال"; }
    public static String autoLocNote(boolean en){
        return en?"If you move to another area while location is on, your place and "
            +"times update by themselves after you are 5 km or more away, with "
            +"battery-friendly checks (at most one snapshot every 15 minutes)."
            :"إذا انتقلت لمنطقة أخرى والموقع يعمل، يُحدَّث موقعك ومواقيتك وحدها "
            +"بعد ابتعادك ٥ كم فأكثر، بمراقبة اقتصادية للبطارية (لقطة كل ربع ساعة على الأكثر)."; }
    public static String volumeLabel(int pct,boolean en){
        return en?"Adhan volume: "+pct+"%":"حجم صوت الأذان: "+digits(""+pct,false)+"٪"; }
    public static String volumeNote(boolean en){
        return en?"This volume is saved in the app; the adhan and its sample play "
            +"at it whatever the phone volume is, and the phone's alarm volume "
            +"returns to what it was after the adhan ends."
            :"يُحفظ هذا الحجم في التطبيق، ويُشغَّل به الأذان ونموذجه "
            +"مهما كان حجم صوت الهاتف، ويعود حجم منبّه الهاتف كما كان بعد انتهائه."; }
    public static String manualCoords(boolean en){
        return en?"Coordinates manually (if you have no location)"
                 :"الإحداثيات يدويًا (لمن لا موقع عنده)"; }
    public static String methodLabel(boolean en){
        return en?"Calculation method":"طريقة الحساب"; }
    public static String asrLabel(boolean en){
        return en?"Asr school":"مذهب العصر"; }
    public static String[] asrOptions(boolean en){
        return en?new String[]{"Asr: shadow equal to the object (majority)",
                               "Asr: shadow twice the object (Hanafi)"}
                 :new String[]{"العصر: ظل مثل الشيء (الجمهور)",
                              "العصر: ظل مثليه (الحنفية)"}; }
    public static String save(boolean en){ return en?"Save":"حفظ"; }
    public static String cancel(boolean en){ return en?"Cancel":"إلغاء"; }
    public static String ok(boolean en){ return en?"OK":"حسنًا"; }
    public static String checkCoords(boolean en){
        return en?"Check the coordinates":"تحقق من الإحداثيات"; }
    private static final String[] METHODS_EN={
        "Oman — Ministry of Awqaf (18°/18° +5 min precaution)",
        "Muslim World League (18°/17°)",
        "Gulf (19.5°, Isha 90 min after Maghrib)",
        "Umm al-Qura — Makkah (18.5°, Isha 90 min after Maghrib)",
        "Egyptian Authority (19.5°/17.5°)",
        "North America ISNA (15°/15°)"};
    public static String methodName(int i,boolean en){
        int k=Math.max(0,Math.min(i,PrayerCalc.METHODS.length-1));
        return en?METHODS_EN[k]:PrayerCalc.METHODS[k].name; }

    // ---- الموقع والتحديث التلقائي: حوارات ورسائل ----
    public static String autoLocOffToast(boolean en){
        return en?"Automatic update when moving turned off"
                 :"توقف التحديث التلقائي عند الانتقال"; }
    public static String bgTitle(boolean en){
        return en?"Updating while you are outside the app":"التحديث وأنت خارج التطبيق"; }
    public static String bgMsg(boolean en){
        return en?"For your place to update automatically when you move while the "
            +"app is closed, it needs the “Allow all the time” location permission. "
            +"Tap “Request permission”, then choose it on the next screen. "
            +"Without it, updating works only while you use the app."
            :"ليُحدَّث موقعك تلقائيًا عند انتقالك والتطبيق مغلق، يحتاج إذن الموقع "
            +"«السماح طوال الوقت». اضغط «طلب الإذن» ثم اختره في الشاشة التالية. "
            +"وبدونه يعمل التحديث أثناء استعمالك التطبيق فقط."; }
    public static String requestPerm(boolean en){
        return en?"Request permission":"طلب الإذن"; }
    public static String notNow(boolean en){ return en?"Not now":"ليس الآن"; }
    public static String autoLocOnToast(boolean en){
        return en?"Your place will update automatically if you move to another area"
                 :"سيُحدَّث موقعك تلقائيًا إذا انتقلت لمنطقة أخرى"; }
    public static String locPermDeniedTitle(boolean en){
        return en?"Location permission denied":"إذن الموقع مرفوض"; }
    public static String autoLocDeniedMsg(boolean en){
        return en?"Automatic update when moving will not work without location "
            +"permission, and your current place will not change."
            :"لن يعمل التحديث التلقائي عند الانتقال بلا إذن موقع، "
            +"ولن يتغير موقعك الحالي."; }
    public static String autoLocBgToast(boolean en){
        return en?"Your place will update automatically when you move, "
            +"even if the app is closed"
            :"سيُحدَّث موقعك تلقائيًا عند انتقالك ولو كان التطبيق مغلقًا"; }
    public static String autoLocFgToast(boolean en){
        return en?"Automatic update works only while you use the app"
            :"يعمل التحديث التلقائي أثناء استعمالك التطبيق فقط"; }
    public static String locDeniedMsg(boolean en){
        return en?"Your current place will not change. To locate yourself by GPS, "
            +"allow location permission, or enter your coordinates manually in Settings."
            :"لن يتغير موقعك الحالي. إن أردت تحديد موقعك بـGPS فاسمح بإذن الموقع، "
            +"أو اكتب إحداثياتك يدويًا في الإعدادات."; }
    public static String locOffTitle(boolean en){
        return en?"Location is off":"الموقع مطفأ"; }
    public static String locOffMsg(boolean en){
        return en?"Location (GPS) is off on your phone, so I cannot find your area. "
            +"Turn it on from the quick settings, then tap “Locate Me (GPS)” again, "
            +"or enter your coordinates manually in Settings."
            :"الموقع (GPS) مطفأ في هاتفك، فلا أستطيع تحديد منطقتك. "
            +"شغّله من الإعدادات السريعة ثم اضغط «تحديد موقعي GPS» مرة أخرى، "
            +"أو اكتب إحداثياتك يدويًا في الإعدادات."; }
    public static String openLocSettings(boolean en){
        return en?"Open location settings":"فتح إعدادات الموقع"; }
    public static String locating(boolean en){
        return en?"Locating you…":"جارٍ تحديد موقعك…"; }
    public static String noLocPermToast(boolean en){
        return en?"No location permission; your current place will not change"
                 :"لا إذن للموقع، لن يتغير موقعك الحالي"; }
    public static String locFailTitle(boolean en){
        return en?"Could not locate you":"تعذّر تحديد الموقع"; }
    public static String locFailMsg(boolean en){
        return en?"No location arrived within half a minute, and your current place "
            +"will not change. Try in an open place under the sky, or enter your "
            +"coordinates manually in Settings."
            :"لم تصل لقطة موقع خلال نصف دقيقة، ولن يتغير موقعك الحالي. "
            +"جرّب في مكان مفتوح تحت السماء، أو اكتب إحداثياتك يدويًا في الإعدادات."; }
    public static String fixToast(boolean fallback,double lat,double lng,boolean en){
        if(en) return (fallback?"Used your last known location. ":"Located you. ")
            +"Your area's times are calculated: "
            +String.format(Locale.US,"%.4f, %.4f",lat,lng);
        return (fallback?"استعملت آخر موقع معروف. ":"حُدد موقعك. ")
            +"حُسبت مواقيت منطقتك: "
            +digits(String.format(Locale.US,"%.4f، %.4f",lat,lng),false); }

    // ---- الإشعارات والأذان ----
    public static String adhanChannel(boolean en){
        return en?"Adhan alert":"تنبيه الأذان"; }
    public static String adhanChannelDesc(boolean en){
        return en?"Alert when a prayer time begins":"تنبيه عند دخول وقت الصلاة"; }
    public static String adhanSoundChannel(boolean en){
        return en?"Adhan sound":"صوت الأذان"; }
    public static String stopAdhan(boolean en){
        return en?"Stop Adhan":"إيقاف الأذان"; }
    public static String prayerTimeTitle(int idx,boolean en){
        return en?"It is time for "+PrayerCalc.NAMES_EN[idx]+" prayer"
                 :"حان وقت صلاة "+PrayerCalc.NAMES_AR[idx]; }
    public static String defaultTitle(boolean en){
        return en?"Prayer time":"حان وقت الصلاة"; }
    public static String notifText(boolean en){
        return en?AYAH+"\n"+ayahTranslation(true):AYAH; }

    // ---- الأسماء والتواريخ والأوقات ----
    public static String prayerName(int i,boolean en){
        return en?PrayerCalc.NAMES_EN[i]:PrayerCalc.NAMES_AR[i]; }
    /** الاسم الثاني في صف اللوحة: اللغة الأخرى جانب الأولى كما في ساعة المسجد */
    public static String prayerNameOther(int i,boolean en){
        return en?PrayerCalc.NAMES_AR[i]:PrayerCalc.NAMES_EN[i]; }
    /** حرف الصباح/المساء: عربيًا «ص»/«م» يسار التوقيت،
     *  وإنجليزيًا AM/PM في الجانب الأيمن (1.22 بطلب Hilal) */
    public static String amPm(int hourOfDay,boolean en){
        int h=((hourOfDay%24)+24)%24;
        return en?(h<12?"AM":"PM"):Themes.amPmMarker(h); }
    /** وقت الصلاة: إنجليزيًا نظام ٢٤ ساعة بصفر بادئ مع AM/PM
     *  في الجانب الأيمن (1.22: «05:22 AM» و«15:12 PM» و«17:33 PM»
     *  و«18:48 PM»)، وعربيًا ١٢ ساعة مع «ص»/«م»
     *  (1.16: «٣:١٢ م»؛ وفي نص عربي الاتجاه يقع الحرف يسار التوقيت،
     *  وأرقامه عربية 1.23) */
    public static String fmtTime(double hours,boolean en){
        String[] p=fmtTimeParts(hours,en);
        return p[1].isEmpty()?p[0]:p[0]+" "+p[1]; }
    /** التوقيت وحرف الصباح/المساء منفصلين: اللوحة ترسم الحرف
     *  أصغر جانب التوقيت على سطر واحد بالأبيض الثلجي باللغتين،
     *  يمينًا في الإنجليزية ويسارًا في العربية باتجاه العرض */
    /** سطر تواقيت اليوم في الودجت (1.28): كل صلاة وتوقيتها
     *  وحرفها وحدة لا تنفصل عند الالتفاف — مسافات غير قابلة
     *  للكسر داخل الوحدة، والكسر بين الوحدات فقط؛ كان حرف «م»
     *  بجانب العصر ينفصل وينزل سطرًا وحده في لقطة Hilal */
    public static String timesLine(double[] t,boolean en){
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<6;i++){
            if(i>0)sb.append("   ");
            String[] p=fmtTimeParts(t[i],en);
            sb.append(prayerName(i,en)).append('\u00A0').append(p[0]);
            if(!p[1].isEmpty())sb.append('\u00A0').append(p[1]);
        }
        return sb.toString(); }
    public static String[] fmtTimeParts(double hours,boolean en){
        int total=(int)Math.round(hours*60);
        total=((total%1440)+1440)%1440;
        int h=total/60;
        if(en) return new String[]{String.format(Locale.US,"%02d:%02d",
            h,total%60),amPm(h,true)};
        int shown=h%12==0?12:h%12;
        return new String[]{digits(String.format(Locale.US,"%d:%02d",
            shown,total%60),false),amPm(h,false)}; }
    /** عدّاد ساعة الودجت بأرقام لغة العرض: إنجليزيًا نظام
     *  ٢٤ ساعة بصفر بادئ «06:13» و«17:05» مع AM/PM يمينه
     *  (1.22 بطلب Hilal)، وعربيًا ١٢ ساعة «٥:٤٥» مع «ص» يساره */
    public static String clockText(int hourOfDay,int minute,boolean en){
        int h=((hourOfDay%24)+24)%24;
        if(en) return String.format(Locale.US,"%02d:%02d",
            h,((minute%60)+60)%60);
        return digits(String.format(Locale.US,"%d:%02d",
            h%12==0?12:h%12,((minute%60)+60)%60),false); }
    /** التوقيت العلوي الكبير المباشر في لوحة التطبيق (1.20 بطلب Hilal):
     *  إنجليزيًا نظام ٢٤ ساعة بصفر بادئ وبلا حرف («17:05:09»)،
     *  وعربيًا نظام ١٢ ساعة مع «ص»/«م» منفصلة لترسم أصغر جانبه
     *  بالأبيض الثلجي، وفي نص عربي الاتجاه تقع يسار التوقيت.
     *  بقية التواقيت (صفوف الصلوات والودجت) كما في 1.22. */
    public static String[] panelClockParts(int hourOfDay,int minute,int second,boolean en){
        int h=((hourOfDay%24)+24)%24;
        int m=((minute%60)+60)%60, s=((second%60)+60)%60;
        if(en) return new String[]{String.format(Locale.US,"%02d:%02d:%02d",h,m,s),""};
        return new String[]{digits(String.format(Locale.US,"%02d:%02d:%02d",
            h%12==0?12:h%12,m,s),false),amPm(h,false)}; }
    public static String remaining(long ms,boolean en){
        if(ms<0)ms=0;
        long s=ms/1000, h=s/3600, m=(s%3600)/60, sec=s%60;
        if(en){
            if(h>0) return h+" h "+m+" min";
            if(m>0) return m+" min "+sec+" s";
            return sec+" s";
        }
        if(h>0) return digits(h+" ساعة و"+m+" دقيقة",false);
        if(m>0) return digits(m+" دقيقة و"+sec+" ثانية",false);
        return digits(sec+" ثانية",false); }
    private static final String[] HIJRI_AR={"محرم","صفر","ربيع الأول","ربيع الآخر",
        "جمادى الأولى","جمادى الآخرة","رجب","شعبان","رمضان","شوال","ذو القعدة","ذو الحجة"};
    private static final String[] HIJRI_EN={"Muharram","Safar","Rabi' al-awwal",
        "Rabi' al-akhir","Jumada al-ula","Jumada al-akhirah","Rajab","Sha'ban",
        "Ramadan","Shawwal","Dhu al-Qa'dah","Dhu al-Hijjah"};
    public static String hijri(Calendar cal,boolean en){
        try{
            java.time.LocalDate ld=java.time.LocalDate.of(cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH)+1,cal.get(Calendar.DAY_OF_MONTH));
            java.time.chrono.HijrahDate hd=java.time.chrono.HijrahDate.from(ld);
            int month=hd.get(java.time.temporal.ChronoField.MONTH_OF_YEAR)-1;
            return digits(hd.get(java.time.temporal.ChronoField.DAY_OF_MONTH)+" "
                 +(en?HIJRI_EN[month]:HIJRI_AR[month])+" "
                 +hd.get(java.time.temporal.ChronoField.YEAR)+(en?" AH":" هـ"),en);
        }catch(Exception e){ return ""; } }
    private static final String[] DAYS_AR={"الأحد","الاثنين","الثلاثاء","الأربعاء",
        "الخميس","الجمعة","السبت"};
    private static final String[] DAYS_EN={"Sunday","Monday","Tuesday","Wednesday",
        "Thursday","Friday","Saturday"};
    private static final String[] MONTHS_AR={"يناير","فبراير","مارس","أبريل","مايو",
        "يونيو","يوليو","أغسطس","سبتمبر","أكتوبر","نوفمبر","ديسمبر"};
    private static final String[] MONTHS_EN={"January","February","March","April",
        "May","June","July","August","September","October","November","December"};
    public static String gregorian(Calendar cal,boolean en){
        int dow=cal.get(Calendar.DAY_OF_WEEK)-1;
        int mon=cal.get(Calendar.MONTH);
        return digits((en?DAYS_EN[dow]+", ":"")+(!en?DAYS_AR[dow]+" ":"")
            +cal.get(Calendar.DAY_OF_MONTH)+" "
            +(en?MONTHS_EN[mon]:MONTHS_AR[mon])+" "+cal.get(Calendar.YEAR),en); }
    /** اسم المدينة المحفوظ بلغة العرض: المعروف يُترجم، و«قرب كذا» و«موقعي»
     *  تُترجم صيغتهما، واسم أدق من Geocoder لا نعرف مقابله يبقى كما هو.
     *  1.65: «ولاية أدم (GPS)» من الترميز العكسي بقيت عربية في الودجت
     *  الإنجليزي (لقطة Hilal) لأن البادئة منعت مطابقة المدينة؛ صارت
     *  بادئات ولاية/محافظة/مدينة/قرية/منطقة تُترجم مع اسمها المعروف،
     *  والعكس عند الرجوع للعربية إن حُفظ الاسم بالإنجليزية. */
    public static String city(String stored,boolean en){
        if(stored==null) return "";
        String s=stored.trim();
        boolean gps=s.endsWith("(GPS)");
        String core=gps?s.substring(0,s.length()-5).trim():s;
        String[] parts=core.split(en?"،":",");
        StringBuilder out=new StringBuilder();
        for(int i=0;i<parts.length;i++){
            if(i>0) out.append(en?", ":"، ");
            out.append(en?cityPartEn(parts[i].trim()):cityPartAr(parts[i].trim()));
        }
        String r=out.toString();
        if(gps) r+=" (GPS)";
        return en?r:digits(r,false);
    }
    private static String cityPartEn(String core){
        if(core.equals("موقعي")) return "My location";
        String[][] prefixes={{"قرب ","Near "},{"ولاية ","Wilayat "},
            {"مدينة ",""},{"قرية ",""},{"منطقة ",""}};
        for(String[] pre:prefixes){
            if(core.startsWith(pre[0])){
                String rest=core.substring(pre[0].length()).trim();
                String tr=CityName.englishName(rest);
                if(tr!=null) return pre[1]+tr;
                if(pre[0].equals("قرب ")) return "Near "+rest;
                return core;
            }
        }
        if(core.startsWith("محافظة ")){
            String rest=core.substring("محافظة ".length()).trim();
            String g=CityName.governorateEn(rest);
            if(g!=null) return g+" Governorate";
            String tr=CityName.englishName(rest);
            if(tr!=null) return tr+" Governorate";
            return core;
        }
        if(core.equals("عُمان")||core.equals("عمان")) return "Oman";
        String tr=CityName.englishName(core);
        return tr!=null?tr:core;
    }
    private static String cityPartAr(String core){
        if(core.equalsIgnoreCase("My location")) return "موقعي";
        if(core.equalsIgnoreCase("Oman")) return "عُمان";
        String[][] prefixes={{"Near ","قرب "},{"Wilayat ","ولاية "},
            {"Wilayah ","ولاية "}};
        for(String[] pre:prefixes){
            if(core.regionMatches(true,0,pre[0],0,pre[0].length())){
                String rest=core.substring(pre[0].length()).trim();
                String tr=CityName.arabicName(rest);
                if(tr!=null) return pre[1]+tr;
                return core;
            }
        }
        if(core.toLowerCase(java.util.Locale.US).endsWith(" governorate")){
            String rest=core.substring(0,core.length()-" governorate".length()).trim();
            String g=CityName.governorateAr(rest);
            if(g!=null) return "محافظة "+g;
            String tr=CityName.arabicName(rest);
            if(tr!=null) return "محافظة "+tr;
            return core;
        }
        String tr=CityName.arabicName(core);
        return tr!=null?tr:core;
    }
}
