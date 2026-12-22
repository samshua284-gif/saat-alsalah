import com.saat.alsalah.ReverseName;
import java.nio.file.*;
public class ReverseNameTest {
    static int pass=0, fail=0;
    static void eq(String name,Object got,Object want){
        if(want==null?got==null:want.equals(got)){pass++;}
        else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void ok(String name,boolean cond){
        if(cond){pass++;}else{fail++;System.out.println("FAIL "+name);}
    }
    public static void main(String[] a)throws Exception{
        // رد Nominatim لمدينة في بلد آخر بالعربية: الاسم مع الدولة
        String riyadh="{\"place_id\":1,\"name\":\"الرياض\",\"address\":"
            +"{\"city\":\"الرياض\",\"state\":\"منطقة الرياض\","
            +"\"country\":\"السعودية\",\"country_code\":\"sa\"}}";
        eq("riyadh ar",ReverseName.parse(riyadh,false),"الرياض، السعودية");
        // بلا حقل name: المدينة من العنوان
        String cairo="{\"address\":{\"city\":\"القاهرة\","
            +"\"country\":\"مصر\",\"country_code\":\"eg\"}}";
        eq("cairo ar",ReverseName.parse(cairo,false),"القاهرة، مصر");
        // بلدة وقرية ومحافظة بالترتيب
        eq("town",ReverseName.parse(
            "{\"address\":{\"town\":\"Townsville\",\"country\":\"Australia\"}}",true),
            "Townsville, Australia");
        eq("village",ReverseName.parse(
            "{\"address\":{\"village\":\"قرية\",\"county\":\"محافظة\","
            +"\"country\":\"الأردن\"}}",false),"قرية، الأردن");
        // 1.71: محافظة وحدها بلا مكان قريب لا تُعرض كأنها المكان
        eq("county only",ReverseName.parse(
            "{\"address\":{\"county\":\"محافظة\",\"country\":\"الأردن\"}}",false),
            "الأردن");
        // عُمان: الدولة تُحذف فلا يتغير اسم مدنها
        eq("oman no country",ReverseName.parse(
            "{\"name\":\"أدم\",\"address\":{\"town\":\"أدم\","
            +"\"country\":\"عُمان\"}}",false),"أدم");
        eq("oman en",ReverseName.compose("Adam","Oman",true),"Adam");
        // هروب يونيكود في الرد
        eq("unicode escape",ReverseName.parse(
            "{\"addresstype\":\"city\",\"name\":\"\\u0627\\u0644\\u0631\\u064a\\u0627\\u0636\","
            +"\"address\":{\"country\":\"\\u0627\\u0644\\u0633\\u0639\\u0648\\u062f\\u064a\\u0629\"}}",
            false),"الرياض، السعودية");
        // فشل صريح أو فراغ: لا اسم مخترع
        eq("error null",ReverseName.parse(
            "{\"error\":\"Unable to geocode\"}",false),null);
        eq("empty null",ReverseName.parse("",false),null);
        eq("null null",ReverseName.parse(null,false),null);
        eq("no fields null",ReverseName.parse("{\"address\":{}}",false),null);
        // الرابط بلغة التطبيق وإحداثياته
        ok("url ar",ReverseName.url(24.7136,46.6753,false).contains(
            "accept-language=ar&lat=24.7136&lon=46.6753"));
        ok("url en",ReverseName.url(30.0444,31.2357,true).contains(
            "accept-language=en"));
        // الاسم العام وحده يحتاج تسمية
        ok("generic manual",ReverseName.isGeneric("موقعي"));
        ok("generic gps",ReverseName.isGeneric("موقعي (GPS)"));
        ok("generic null",ReverseName.isGeneric(null));
        ok("real not generic",!ReverseName.isGeneric("الرياض، السعودية"));
        ok("adam not generic",!ReverseName.isGeneric("أدم"));
        // التوصيل في التطبيق: اليدوي والفتح والمانيفست
        String main=new String(Files.readAllBytes(Paths.get(
            System.getenv("HOME"),
            "workspace/prayer-clock/java/com/saat/alsalah/MainActivity.java")),"UTF-8");
        ok("manual triggers reverse",main.contains("refineCityName(la,ln,false)"));
        ok("open heals generic",main.contains("ReverseName.isGeneric(prefs.city)"));
        ok("name saved widget panel",main.contains(
                "?cur.cityEn:cityEn;")
            &&main.contains("PrayerWidget.updateAll(this); refresh();"));
        // 1.68: إحداثية بلد آخر نجحت وبقي اسم مكانها عربيًا في
        // اللوحة والودجت الإنجليزيين (لقطتا Hilal) لأنه حُفظ بلغة
        // إدخاله؛ الاسم صار باللغتين والمحفوظ القديم يُشفى
        ok("other country needs english",
            ReverseName.needsName("الشحانية، قطر","",true));
        ok("other country english saved no fetch",
            !ReverseName.needsName("الشحانية، قطر","Al Shahaniya, Qatar",true));
        ok("known town no english fetch",
            !ReverseName.needsName("ولاية أدم (GPS)","",true));
        ok("generic no needsName",!ReverseName.needsName("موقعي","",true));
        ok("english stored needs arabic",
            ReverseName.needsName("Al Shahaniya, Qatar","Al Shahaniya, Qatar",false));
        ok("known english no arabic fetch",
            !ReverseName.needsName("Adam (GPS)","Adam (GPS)",false));
        eq("display english stored name",
            ReverseName.display("الشحانية، قطر","Al Shahaniya, Qatar",true),
            "Al Shahaniya, Qatar");
        eq("display arabic stored name",
            ReverseName.display("الشحانية، قطر","Al Shahaniya, Qatar",false),
            "الشحانية، قطر");
        eq("display english known town fallback",
            ReverseName.display("أدم (GPS)","",true),"Adam (GPS)");
        ok("display english no arabic",
            !ReverseName.hasArabic(ReverseName.display(
                "الشحانية، قطر","Al Shahaniya, Qatar",true)));
        ok("fetch both languages",main.contains("ReverseName.url(lat,lng,enNow)")
            &&main.contains("ReverseName.url(lat,lng,!enNow)"));
        ok("heal on open and language switch",
            main.split(java.util.regex.Pattern.quote(
                "ReverseName.needsName(prefs.city,prefs.cityEn,en)")).length-1>=3);
        String prefs=new String(Files.readAllBytes(Paths.get(
            System.getenv("HOME"),
            "workspace/prayer-clock/java/com/saat/alsalah/Prefs.java")),"UTF-8");
        ok("cityEn saved and cleared on new coords",
            prefs.contains("\"cityEn\"")
            &&prefs.contains("cityEn=\"\"; nameVer=0;"));
        String widget=new String(Files.readAllBytes(Paths.get(
            System.getenv("HOME"),
            "workspace/prayer-clock/java/com/saat/alsalah/PrayerWidget.java")),"UTF-8");
        ok("panel and widget displayCity",main.contains("prefs.displayCity(en)")
            &&widget.contains("p.displayCity(en)"));
        // 1.71: بلاغ Hilal — إحداثية صحراوية ظهر اسمها محافظة
        // واسعة تحمل اسم مدينة بعيدة عنها؛ الأقرب أو المنطقة بصدق
        String desert="{\"name\":\"محافظة بعيدة\",\"addresstype\":\"county\","
            +"\"address\":{\"county\":\"محافظة بعيدة\","
            +"\"state\":\"المنطقة الشرقية\",\"country\":\"السعودية\"}}";
        eq("desert county not place",ReverseName.parse(desert,false),
            "المنطقة الشرقية، السعودية");
        String desertEn="{\"name\":\"Far Governorate\",\"addresstype\":\"county\","
            +"\"address\":{\"county\":\"Far Governorate\","
            +"\"state\":\"Eastern Province\",\"country\":\"Saudi Arabia\"}}";
        eq("desert county not place en",ReverseName.parse(desertEn,true),
            "Eastern Province, Saudi Arabia");
        eq("near hamlet wins over county",ReverseName.parse(
            "{\"name\":\"محافظة بعيدة\",\"addresstype\":\"county\","
            +"\"address\":{\"hamlet\":\"هجرة قريبة\","
            +"\"county\":\"محافظة بعيدة\",\"state\":\"المنطقة الشرقية\","
            +"\"country\":\"السعودية\"}}",false),"هجرة قريبة، السعودية");
        eq("locality name kept",ReverseName.parse(
            "{\"name\":\"بلدة\",\"addresstype\":\"town\","
            +"\"address\":{\"county\":\"محافظة\",\"country\":\"الأردن\"}}",false),
            "بلدة، الأردن");
        ok("url zoom18",ReverseName.url(24.7136,46.6753,false)
            .contains("zoom=18"));
        ok("county stored needs refine",
            ReverseName.needsRefine("محافظة بعيدة، السعودية",""));
        ok("county en stored needs refine",
            ReverseName.needsRefine("المنطقة الشرقية، السعودية",
                "Far Governorate, Saudi Arabia"));
        ok("near stored no refine",
            !ReverseName.needsRefine("هجرة قريبة، السعودية",
                "Near Hamlet, Saudi Arabia"));
        ok("open heals county name",
            main.contains("ReverseName.needsRefine(prefs.city,prefs.cityEn)"));
        ok("geocoder skips county",main.contains(
            "ReverseName.isCountyOnly(f)"));
        // 1.72: بلاغ Hilal — الاسم نفسه بقي بعد 1.71؛ المحافظة
        // البعيدة لا تُعرض أبدًا ولو فشل الجلب، في أي لغة أو مكان
        eq("county stored display country only",
            ReverseName.display("محافظة بعيدة، السعودية","",false),
            "السعودية");
        eq("county stored display country only en",
            ReverseName.display("محافظة بعيدة، السعودية",
                "Far Governorate, Saudi Arabia",true),
            "Saudi Arabia");
        eq("county no country display generic",
            ReverseName.display("محافظة بعيدة","",false),"موقعي");
        eq("county no country display generic en",
            ReverseName.display("Far Governorate","Far Governorate",true),
            "My location");
        eq("wilaya gov display kept",
            ReverseName.display("ولاية أدم، محافظة الداخلية (GPS)","",false),
            "ولاية أدم، محافظة الداخلية (GPS)");
        ok("wilaya gov no refine",
            !ReverseName.needsRefine("ولاية أدم، محافظة الداخلية (GPS)",
                "Wilayat Adam, Al Dakhiliyah Governorate (GPS)"));
        // المحافظة في أي حقل عنوان تُتخطى للمنطقة الأوسع
        eq("county in city field skipped",ReverseName.parse(
            "{\"address\":{\"city\":\"محافظة بعيدة\","
            +"\"state\":\"المنطقة الشرقية\",\"country\":\"السعودية\"}}",false),
            "المنطقة الشرقية، السعودية");
        eq("county in district field skipped",ReverseName.parse(
            "{\"address\":{\"district\":\"Far Governorate\","
            +"\"state\":\"Eastern Province\",\"country\":\"Saudi Arabia\"}}",true),
            "Eastern Province, Saudi Arabia");
        eq("county in state district skipped",ReverseName.parse(
            "{\"address\":{\"state_district\":\"محافظة بعيدة\","
            +"\"country\":\"السعودية\"}}",false),"السعودية");
        eq("near place still wins",ReverseName.parse(
            "{\"address\":{\"city\":\"محافظة بعيدة\",\"town\":\"بلدة قريبة\","
            +"\"state\":\"المنطقة الشرقية\",\"country\":\"السعودية\"}}",false),
            "بلدة قريبة، السعودية");
        // إعادة الجلب عند العودة والحفظ وتبديل اللغة، وحارس الحفظ
        ok("refine on resume settings language",
            main.split(java.util.regex.Pattern.quote(
                "ReverseName.needsRefine(prefs.city,prefs.cityEn)"))
                .length-1>=4);
        ok("fetched county never saved",
            main.contains("ReverseName.isCountyOnly(nameAr)")
            &&main.contains("ReverseName.isCountyOnly(nameEn)"));
        ok("geocoder all fields county filtered",
            main.contains("a.getSubLocality()")
            &&main.contains("a.getAdminArea()"));

        // 1.73: بلاغ Hilal — ظهر حد إداري واسع باسم بعيد والأقرب
        // بلدة أخرى؛ الحقول الإدارية الواسعة لا تُؤخذ مكانًا،
        // وأقرب مكان مسمى حول الإحداثية يقدَّم على الحد المحتوي
        eq("municipality wide skipped",ReverseName.parse(
            "{\"address\":{\"municipality\":\"بلدة بعيدة\","
            +"\"state\":\"منطقة قريبة\",\"country\":\"السعودية\"}}",false),
            "منطقة قريبة، السعودية");
        eq("district wide skipped",ReverseName.parse(
            "{\"address\":{\"district\":\"Far Town\","
            +"\"state\":\"Near Region\",\"country\":\"Saudi Arabia\"}}",true),
            "Near Region, Saudi Arabia");
        String near="{\"elements\":["
            +"{\"type\":\"node\",\"lat\":20.60,\"lon\":44.90,\"tags\":"
            +"{\"place\":\"town\",\"name\":\"بلدة بعيدة\","
            +"\"name:ar\":\"بلدة بعيدة\",\"name:en\":\"Far Town\"}},"
            +"{\"type\":\"node\",\"lat\":20.51,\"lon\":44.89,\"tags\":"
            +"{\"place\":\"village\",\"name\":\"قرية قريبة\","
            +"\"name:ar\":\"قرية قريبة\",\"name:en\":\"Near Village\"}}]}";
        eq("nearest named ar",ReverseName.parseNearest(near,20.50,44.88,false),
            "قرية قريبة");
        eq("nearest named en",ReverseName.parseNearest(near,20.50,44.88,true),
            "Near Village");
        eq("nearest none far",ReverseName.parseNearest(near,10.0,40.0,false),null);
        eq("nearest empty null",ReverseName.parseNearest("",20.5,44.88,false),null);
        ok("nearest url around",ReverseName.nearestUrl(20.5,44.88)
            .contains("overpass-api.de"));
        ok("old stored name refetched once",
            main.contains("prefs.nameVer<76")
            &&main.contains("cur.nameVer=76"));
        ok("geocoder wide admin dropped",
            !main.contains("a.getSubAdminArea()"));
        // 1.74: بلاغ Hilal — مكان لم يظهر اسمه وبقي «موقعي»؛
        // الاسم الفوري لا يحجبه بحث الأقرب، والبلدة الحدودية
        // تُوجد بمركزها، والعام يُعاد جلبه عند العودة واللغة
        String center="{\"elements\":[{\"type\":\"relation\","
            +"\"center\":{\"lat\":20.51,\"lon\":44.89},\"tags\":"
            +"{\"place\":\"town\",\"name\":\"بلدة حدودية\","
            +"\"name:ar\":\"بلدة حدودية\","
            +"\"name:en\":\"Border Town\"}}]}";
        eq("nearest center ar",ReverseName.parseNearest(center,20.50,44.88,false),
            "بلدة حدودية");
        eq("nearest center en",ReverseName.parseNearest(center,20.50,44.88,true),
            "Border Town");
        ok("nearest urls mirrors nwr center",
            ReverseName.nearestUrls(20.5,44.88).length==3
            &&ReverseName.nearestUrls(20.5,44.88)[1]
                .contains("overpass.kumi.systems")
            &&java.net.URLDecoder.decode(
                ReverseName.nearestUrl(20.5,44.88),"UTF-8")
                .contains("nwr")
            &&java.net.URLDecoder.decode(
                ReverseName.nearestUrl(20.5,44.88),"UTF-8")
                .contains("out center tags"));
        ok("nearest parallel name shown first",
            main.contains("nearestThread.start()")
            &&main.contains("boolean shown=saveSnapshot")
            &&main.indexOf("boolean shown=saveSnapshot")
                <main.indexOf("t.join(wait)"));
        ok("generic refetched on resume and language",
            main.split(java.util.regex.Pattern.quote(
                "ReverseName.isGeneric(prefs.city)")).length-1>=3);
        ok("new coords reset name version",
            prefs.contains("nameVer=0;"));
        ok("mirror fallback wired",
            main.contains("ReverseName.nearestUrls(lat,lng)"));
        // 1.75: بلاغ Hilal — الاسم يظهر بنجاح لكن بعد نحو
        // ٣٠ ثانية؛ الجلب كان متسلسلًا والمرايا تباعًا. صار
        // الكل بالتوازي ولغة العرض تظهر فور وصولها
        ok("display language fetched first and shown on arrival",
            main.contains("ReverseName.url(lat,lng,enNow)")
            &&main.contains("first.await(9")
            &&main.indexOf("first.await(9")
                <main.indexOf("t.join(wait)"));
        ok("mirrors race in parallel",
            main.contains("win.compareAndSet(null,json)")
            &&main.contains("done.await(10"));
        ok("short timeouts no thirty second wait",
            main.contains("fetchJson(url,5000,9000,gen)")
            &&!main.contains("Thread.sleep(4000)")
            &&!main.contains("setReadTimeout(15000)")
            &&java.net.URLDecoder.decode(
                ReverseName.nearestUrl(20.5,44.88),"UTF-8")
                .contains("[timeout:8]"));
        ok("partial save keeps other language",
            main.contains("cityEn.isEmpty()&&!cur.cityEn.isEmpty()"));
        // 1.76: تشخيص Hilal — الحفظ الأول يتأخر والحفظ الثاني
        // يُخرج الموقع تلقائيًا؛ حارس الجلب الواحد كان يُسقط
        // طلب الحفظ الأول إن كان جلب سابق جاريًا. صار الطلب
        // الجديد يبدأ فورًا ويُلغي الجيل السابق
        ok("first save not dropped by running fetch",
            !main.contains("if(refiningName) return;")
            &&main.contains("gen=nameGen.incrementAndGet()")
            &&main.contains("if(key.equals(refiningKey)) return;"));
        ok("superseded fetch cancelled and not saved",
            main.contains("e.getKey().disconnect()")
            &&main.contains("if(gen!=nameGen.get()) return;")
            &&main.contains("activeConns.put(c,gen)"));
        String manifest=new String(Files.readAllBytes(Paths.get(
            System.getenv("HOME"),
            "workspace/prayer-clock/AndroidManifest.xml")),"UTF-8");
        ok("internet permission",manifest.contains(
            "android.permission.INTERNET"));
        System.out.println("ReverseNameTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
