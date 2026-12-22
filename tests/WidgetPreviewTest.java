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
        ok("previewLayout set",info.contains("android:previewLayout=\"@layout/widget_medium\""));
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
        System.out.println("WidgetPreviewTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
