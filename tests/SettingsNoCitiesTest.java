import java.nio.file.*;
public class SettingsNoCitiesTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String path=a.length>0?a[0]
            :"java/com/saat/alsalah/MainActivity.java";
        String s=Files.readString(Path.of(path));
        // نصوص الإعدادات باللغتين في Lang.java منذ 1.13
        String lang=Files.readString(Path.of(
            "java/com/saat/alsalah/Lang.java"));
        String all=s+lang;
        // لا قائمة مدن في الإعدادات
        is("no CITIES",s.contains("CITIES"),false);
        is("no city spinner",s.contains("citySpinner")||s.contains("citySp"),false);
        is("no city label",s.contains("label(\"المدينة\")"),false);
        is("no choose city msg",s.contains("اختر مدينتك"),false);
        // الباقي كما هو: GPS والتحديث التلقائي والإحداثيات وطريقة الحساب ومذهب العصر
        is("gps button",all.contains("تحديد موقعي GPS"),true);
        is("auto update",all.contains("تحديث تلقائي عند الانتقال"),true);
        is("manual coords",all.contains("الإحداثيات يدويًا (لمن لا موقع عنده)"),true);
        is("method",all.contains("طريقة الحساب"),true);
        is("asr",all.contains("مذهب العصر"),true);
        System.out.println("SettingsNoCitiesTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
