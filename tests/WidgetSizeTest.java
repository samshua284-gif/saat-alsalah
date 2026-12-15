import com.saat.alsalah.WidgetSize;
public class WidgetSizeTest {
    static int pass=0, fail=0;
    static void eq(String name,int got,int want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a){
        eq("tiny 70x40",WidgetSize.layoutFor(70,40),WidgetSize.SMALL);
        eq("2x1 160x70",WidgetSize.layoutFor(160,70),WidgetSize.SMALL);
        eq("narrow tall",WidgetSize.layoutFor(120,250),WidgetSize.SMALL);
        eq("4x2 320x140",WidgetSize.layoutFor(320,140),WidgetSize.MEDIUM);
        eq("4x3 320x220",WidgetSize.layoutFor(320,220),WidgetSize.LARGE);
        eq("screenshot big",WidgetSize.layoutFor(360,420),WidgetSize.LARGE);
        // 1.15: عدّاد الودجت الإنجليزي أصغر قليلًا في الأحجام الثلاثة،
        // وحرفه معه، والعربي كما كان
        eq("clock large ar",WidgetSize.clockSp(WidgetSize.LARGE,false),40);
        eq("clock large en smaller 1.21",WidgetSize.clockSp(WidgetSize.LARGE,true),31);
        eq("clock medium ar",WidgetSize.clockSp(WidgetSize.MEDIUM,false),34);
        eq("clock medium en smaller 1.21",WidgetSize.clockSp(WidgetSize.MEDIUM,true),26);
        eq("clock small ar",WidgetSize.clockSp(WidgetSize.SMALL,false),26);
        eq("clock small en smaller 1.21",WidgetSize.clockSp(WidgetSize.SMALL,true),20);
        eq("ampm large en smaller 1.21",WidgetSize.amPmSp(WidgetSize.LARGE,true),18);
        eq("ampm medium en smaller 1.21",WidgetSize.amPmSp(WidgetSize.MEDIUM,true),16);
        eq("ampm small en smaller 1.21",WidgetSize.amPmSp(WidgetSize.SMALL,true),13);
        eq("ampm large ar kept",WidgetSize.amPmSp(WidgetSize.LARGE,false),24);
        System.out.println("WidgetSizeTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
