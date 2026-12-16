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
        eq("county only",ReverseName.parse(
            "{\"address\":{\"county\":\"محافظة\",\"country\":\"الأردن\"}}",false),
            "محافظة، الأردن");
        // عُمان: الدولة تُحذف فلا يتغير اسم مدنها
        eq("oman no country",ReverseName.parse(
            "{\"name\":\"أدم\",\"address\":{\"town\":\"أدم\","
            +"\"country\":\"عُمان\"}}",false),"أدم");
        eq("oman en",ReverseName.compose("Adam","Oman",true),"Adam");
        // هروب يونيكود في الرد
        eq("unicode escape",ReverseName.parse(
            "{\"name\":\"\\u0627\\u0644\\u0631\\u064a\\u0627\\u0636\","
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
        ok("name saved widget panel",main.contains("cur.city=city; cur.save()")
            &&main.contains("PrayerWidget.updateAll(this); refresh();"));
        String manifest=new String(Files.readAllBytes(Paths.get(
            System.getenv("HOME"),
            "workspace/prayer-clock/AndroidManifest.xml")),"UTF-8");
        ok("internet permission",manifest.contains(
            "android.permission.INTERNET"));
        System.out.println("ReverseNameTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
