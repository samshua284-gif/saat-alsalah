import com.saat.alsalah.CoordInput;
import java.nio.file.*;
import java.util.*;
public class CoordPasteTest {
    static int pass=0, fail=0;
    static void eq(String name,Object got,Object want){
        if(Objects.equals(got,want)){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void is(String name,boolean got){ eq(name,got,true); }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        // لصق الزوج كما ينسخه الحارس: فاصلة ومسافة
        eq("pair comma",Arrays.toString(CoordInput.pair("22.9333, 57.5333")),
            "[22.9333, 57.5333]");
        eq("pair space",Arrays.toString(CoordInput.pair("22.9333 57.5333")),
            "[22.9333, 57.5333]");
        eq("pair negative",Arrays.toString(CoordInput.pair("-33.86, 151.21")),
            "[-33.86, 151.21]");
        // أرقام عربية مشرقية وفاصلة عشرية عربية
        eq("pair arabic digits",Arrays.toString(CoordInput.pair("٢٢٫٩٣٣٣، ٥٧٫٥٣٣٣")),
            "[22.9333, 57.5333]");
        eq("single clean",CoordInput.single(" 57.5333 "), "57.5333");
        eq("single arabic",CoordInput.single("٥٧٫٥٣٣٣"), "57.5333");
        eq("no number",CoordInput.single("صور"), null);
        eq("one is not pair",CoordInput.pair("22.9333"), null);
        // التوصيل في الواجهة: مصفاة لصق للحقلين وتحديد الكل عند اللمس
        String main=Files.readString(Path.of(base+
            "/java/com/saat/alsalah/MainActivity.java"));
        is("lat paste filter",main.contains("pasteFilter(latEt,lngEt,true)"));
        is("lng paste filter",main.contains("pasteFilter(lngEt,latEt,false)"));
        is("long clickable",main.contains("setLongClickable(true)"));
        is("select all on focus",main.contains("setSelectAllOnFocus(true)"));
        // الحقول فوق الكيبورد: تمرير للإعدادات وانكماش النافذة وتمرير للحقل
        is("settings scroll",main.contains("settingsScroll.addView(form)"));
        is("dialog adjust resize",main.contains("SOFT_INPUT_ADJUST_RESIZE"));
        is("scroll to field",main.contains("smoothScrollTo(0,"));
        String manifest=Files.readString(Path.of(base+"/AndroidManifest.xml"));
        is("manifest adjustResize",manifest.contains(
            "android:windowSoftInputMode=\"adjustResize\""));
        System.out.println("CoordPasteTest "+pass+"/"+(pass+fail));
        if(fail>0) System.exit(1);
    }
}
