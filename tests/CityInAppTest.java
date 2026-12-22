import java.nio.file.*;
public class CityInAppTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        // اسم المدينة بارز في لوحة التطبيق: خط كبير بلون السمة المميز، لا صغيرًا خافتًا
        is("city prominent",main.contains("cityTv=text(\"\",24,\"#8A5A2B\",true)"),true);
        is("city not small muted",main.contains("cityTv=text(\"\",16,\"#7A4A16\""),false);
        is("city on board",main.contains("board.addView(cityTv)"),true);
        is("city text no pin",main.contains("cityTv.setText(prefs.displayCity(en))"),true);
        is("city pin removed",main.contains("cityTv.setText(\"📍"),false);
        // اللوحة تعيد قراءة المحفوظ كل نبضة فينعكس التحديث التلقائي وهي مفتوحة
        int r=main.indexOf("private void refresh(){");
        is("refresh reloads prefs",r>=0&&main.substring(r,r+400).contains("prefs=new Prefs(this);"),true);
        // تحديد الموقع يحدّث الاسم واللوحة والودجت
        is("gps sets city",main.contains("prefs.city=CityName.nearest("),true);
        is("geocoder refines city",main.contains("cur.city=city; cur.cityEn=cityEn; cur.save();"),true);
        // الودجت يعرض الاسم مع الهجري كما كان
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget city",widget.contains("Prefs.hijri(cal,en)+\" · \"+p.displayCity(en)"),true);
        // التحديث التلقائي عند الانتقال يكتب الاسم الجديد ويحدّث الودجت
        String loc=Files.readString(Path.of(base+"/java/com/saat/alsalah/LocationReceiver.java"));
        is("auto sets city",loc.contains("prefs.city=CityName.nearest("),true);
        is("auto saves+widget",loc.contains("prefs.save();")&&loc.contains("PrayerWidget.updateAll(ctx);"),true);
        // 1.34: حفظ الإعدادات لا يمسح الاسم (مقارنة float) واليدوي يُسمى أقرب مدينة
        is("save float compare",main.contains("(float)la!=(float)prefs.lat"),true);
        is("save manual name",main.contains("prefs.city=CityName.manualName(la,ln);"),true);
        is("save no wipe",main.contains("prefs.city=\"موقعي\""),false);
        is("geocoder float compare",main.contains("(float)cur.lat==(float)lat"),true);
        String prefs=Files.readString(Path.of(base+"/java/com/saat/alsalah/Prefs.java"));
        is("prefs heals city",prefs.contains("String healed=CityName.heal(city,lat,lng);"),true);
        System.out.println("CityInAppTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
