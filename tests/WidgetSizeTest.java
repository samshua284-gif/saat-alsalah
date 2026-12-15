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
        // 1.25: كل المعلومات في كل الأحجام بلا قص ولا إخفاء: المحتوى بعد
        // التصغير يلائم الارتفاع الفعلي في كل الأحجام، والأسطر
        // الأساسية (العدّاد والقادمة) ظاهرة دائمًا
        int[][] dims={{320,55},{320,70},{320,85},{320,100},{320,110},{250,60},
            {250,140},{200,70},{170,80},{160,90},{120,100},{320,175},{320,220},{200,180}};
        for(int[] d:dims) for(boolean en:new boolean[]{false,true}){
            int size=WidgetSize.layoutFor(d[0],d[1]);
            double ch=WidgetSize.contentHeightDp(size,en,d[0],d[1]);
            if(ch<=d[1]+2) pass++; else {fail++;
                System.out.println("FAIL fits "+d[0]+"x"+d[1]+" en="+en+" content="+ch);}
        }
        // لقطة Hilal: ودجت عريض قصير تُصغَّر أسطره عن الاسمية
        if(WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)<1.0) pass++;
        else {fail++;System.out.println("FAIL screenshot scale");}
        if(WidgetSize.scaledSp(15,WidgetSize.fitScale(WidgetSize.SMALL,false,320,85))<15) pass++;
        else {fail++;System.out.println("FAIL next shrinks");}
        // الحجم الكافي لا تصغير فيه
        if(WidgetSize.fitScale(WidgetSize.MEDIUM,false,320,140)==1.0) pass++;
        else {fail++;System.out.println("FAIL medium full size");}
        if(WidgetSize.fitScale(WidgetSize.LARGE,false,320,220)==1.0) pass++;
        else {fail++;System.out.println("FAIL large full size");}
        // 1.25: لا سطر يُخفى أبدًا، وكل الأسطر لها حجم في كل تخطيط
        eq("countdown shown tiny",WidgetSize.showCountdown(WidgetSize.SMALL,70,40)?1:0,1);
        for(int size:new int[]{WidgetSize.SMALL,WidgetSize.MEDIUM,WidgetSize.LARGE})
            for(int line=0;line<4;line++)
                if(WidgetSize.lineSp(size,line)>0) pass++;
                else {fail++;System.out.println("FAIL lineSp "+size+"/"+line);}
        eq("countdown shown small wide",WidgetSize.showCountdown(WidgetSize.SMALL,320,85)?1:0,1);
        eq("countdown shown medium",WidgetSize.showCountdown(WidgetSize.MEDIUM,320,110)?1:0,1);
        System.out.println("WidgetSizeTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
