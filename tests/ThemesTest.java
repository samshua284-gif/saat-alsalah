import com.saat.alsalah.Themes;
import java.nio.file.*;
import java.util.*;
public class ThemesTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        // أربع سمات، واختيار باطل يعود للصحراوي
        is("count 4",Themes.COUNT==4,true);
        is("clamp -1",Themes.clamp(-1)==Themes.DESERT,true);
        is("clamp 99",Themes.clamp(99)==Themes.DESERT,true);
        is("clamp night",Themes.clamp(Themes.NIGHT)==Themes.NIGHT,true);
        // كل سمة متميزة في لوحتها ومربعها ونصوص ودجتها
        Set<Integer> boards=new HashSet<>(), swatches=new HashSet<>(), widgets=new HashSet<>();
        for(int i=0;i<Themes.COUNT;i++){
            Themes t=Themes.of(i);
            boards.add(t.boardMid); swatches.add(t.swatchTop); widgets.add(t.wCountdown);
            is("led red "+i,t.ledText==0xFFFF2A2A,true);
        }
        is("boards distinct",boards.size()==4,true);
        is("swatches distinct",swatches.size()==4,true);
        is("widget text distinct",widgets.size()==4,true);
        // 1.44: نص «المتبقي» أكثر شفافية (ألفا D9) في السمات
        // الأربع، وألوانه نفسها بلا تغيير
        for(int i=0;i<Themes.COUNT;i++)
            is("countdown transparent "+i,
                (Themes.of(i).wCountdown>>>24)==0xD9,true);
        String countdownBg=Files.readString(Path.of(
            base+"/res/drawable/widget_countdown_bg.xml"));
        is("countdown rectangle drawable 1.44",
            countdownBg.contains("#2EFFFFFF")
            &&countdownBg.contains("android:radius=\"3dp\""),true);
        // ألوان حُلّة الكتاب نفسها
        is("heritage teal",Themes.of(Themes.HERITAGE).accent==0xFF0F5E5C,true);
        is("night gold",Themes.of(Themes.NIGHT).accent==0xFFE9C766,true);
        is("modern blue",Themes.of(Themes.MODERN).accent==0xFF1458D4,true);
        is("desert brown",Themes.of(Themes.DESERT).accent==0xFF8A5A2B,true);
        // المربعات بلا تسميات، والاختيار محفوظ وينعكس في الودجت
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("squares row",main.contains("paintSquares(sq)"),true);
        is("no theme names in squares",
            main.contains("الصحراوي\")")||main.contains("التراثي\")")
            ||main.contains("الليلي\")")||main.contains("العصري\")"),false);
        is("choice saved",main.contains("prefs.theme=idx; prefs.save();"),true);
        is("widget updated on choice",main.contains("PrayerWidget.updateAll(this);"),true);
        String prefs=Files.readString(Path.of(base+"/java/com/saat/alsalah/Prefs.java"));
        is("theme persisted",prefs.contains("putInt(\"theme\"")&&prefs.contains("getInt(\"theme\""),true);
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget bg per theme",widget.contains("widget_bg_heritage")
            &&widget.contains("widget_bg_night")&&widget.contains("widget_bg_modern"),true);
        is("widget colors per theme",widget.contains("setTextColor(R.id.wNext,th.wNext)"),true);
        for(String f:new String[]{"widget_bg_heritage.xml","widget_bg_night.xml","widget_bg_modern.xml"})
            is("drawable "+f,Files.exists(Path.of(base+"/res/drawable/"+f)),true);
        System.out.println("ThemesTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
