import java.nio.file.*;
public class AyahOrnamentsTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static int count(String s,String sub){
        int n=0,i=0; while((i=s.indexOf(sub,i))>=0){n++;i+=sub.length();} return n;
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        // الآية وحدها بلا علامة ملتصقة بها تنزل أسفلها عند الالتفاف
        is("verse alone",main.contains(
            "TextView ayah=text(\"﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾\""),true);
        is("no inline ornaments",main.contains("❁  ﴿"),false);
        // علامتان فقط، واحدة يمين الآية وواحدة يسارها في صف أفقي واحد
        is("two ornaments",count(main,"text(\"❁\",17")==2,true);
        int right=main.indexOf("ayahRow.addView(ayahRight");
        int verse=main.indexOf("ayahRow.addView(ayah,");
        int left=main.indexOf("ayahRow.addView(ayahLeft");
        is("order right verse left",right>=0&&right<verse&&verse<left,true);
        is("horizontal row",main.contains("ayahRow.setOrientation(LinearLayout.HORIZONTAL);"),true);
        is("vertically centered",main.contains("ayahRow.setGravity(Gravity.CENTER_VERTICAL);"),true);
        // عرضا العلامتين متساويان والآية بينهما بوزن يملأ الوسط: تناظر تام
        is("equal ornament widths",
            count(main,"new LinearLayout.LayoutParams(dp(28),-2)")==2,true);
        is("verse fills middle",main.contains(
            "ayahRow.addView(ayah,new LinearLayout.LayoutParams(0,-2,1));"),true);
        // العلامتان والآية بحجم ولون واحدين فيتلونان مع السمة معًا
        is("same size and color",
            count(main,"17,\"#7A4A16\",true)")==3,true);
        System.out.println("AyahOrnamentsTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
