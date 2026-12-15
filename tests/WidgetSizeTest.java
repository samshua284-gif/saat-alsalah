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
        eq("clock large ar 1.31",WidgetSize.clockSp(WidgetSize.LARGE,false),46);
        eq("clock large en 1.31",WidgetSize.clockSp(WidgetSize.LARGE,true),35);
        eq("clock medium ar 1.31",WidgetSize.clockSp(WidgetSize.MEDIUM,false),38);
        eq("clock medium en 1.31",WidgetSize.clockSp(WidgetSize.MEDIUM,true),29);
        eq("clock small ar 1.31",WidgetSize.clockSp(WidgetSize.SMALL,false),30);
        eq("clock small en 1.31",WidgetSize.clockSp(WidgetSize.SMALL,true),23);
        eq("ampm large en 1.31",WidgetSize.amPmSp(WidgetSize.LARGE,true),21);
        eq("ampm medium en 1.31",WidgetSize.amPmSp(WidgetSize.MEDIUM,true),18);
        eq("ampm small en 1.31",WidgetSize.amPmSp(WidgetSize.SMALL,true),15);
        eq("ampm large ar 1.31",WidgetSize.amPmSp(WidgetSize.LARGE,false),28);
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
        // 1.26: العربية خصوصًا — ارتفاع سطرها أكبر من اللاتيني
        // فتُصغَّر أكثر، وكل أسطرها تلائم الارتفاع بلا قص عند
        // حجم لقطة Hilal وأصغر منه
        int[][] arDims={{320,85},{320,70},{320,60},{320,55},{250,60},
            {250,55},{200,65},{200,60},{170,70},{160,70},{140,80},{120,90}};
        for(int[] d:arDims){
            int size=WidgetSize.layoutFor(d[0],d[1]);
            double ch=WidgetSize.contentHeightDp(size,false,d[0],d[1]);
            if(ch<=d[1]) pass++; else {fail++;
                System.out.println("FAIL ar fits "+d[0]+"x"+d[1]+" content="+ch);}
        }
        // العربية تُصغَّر أكثر من الإنجليزية في الحجم نفسه
        if(WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)
            <WidgetSize.fitScale(WidgetSize.SMALL,true,320,85)) pass++;
        else {fail++;System.out.println("FAIL ar shrinks more");}
        // 1.31: الكتابة طبيعية كبيرة تملأ الحجمين بلا فراغ:
        // عدّاد الكبير العربي بعد الملاءمة أكبر من اسمي 1.30
        if(WidgetSize.scaledSp(WidgetSize.clockSp(WidgetSize.LARGE,false),
            WidgetSize.fitScale(WidgetSize.LARGE,false,320,220),false)>=46) pass++;
        else {fail++;System.out.println("FAIL large ar natural clock 1.31");}
        if(WidgetSize.contentHeightDp(WidgetSize.MEDIUM,true,320,140)>=115) pass++;
        else {fail++;System.out.println("FAIL medium en fills 1.31");}
        // 1.29: الكبير الطويل تُكبَّر أسطره لتمتلئ بلا فراغ سفلي
        // زائد (لقطة Hilal: فراغ كبير أسفل الودجت الإنجليزي
        // والمغرب والعشاء مقصوصتين بحدّ سطرين في تخطيط الكبير)
        if(WidgetSize.fitScale(WidgetSize.LARGE,false,320,220)>1.0) pass++;
        else {fail++;System.out.println("FAIL large ar fills");}
        if(WidgetSize.fitScale(WidgetSize.LARGE,true,320,220)>1.15) pass++;
        else {fail++;System.out.println("FAIL large en fills");}
        for(boolean en:new boolean[]{false,true}){
            double ch=WidgetSize.contentHeightDp(WidgetSize.LARGE,en,320,220);
            if(ch<=220&&ch>=200) pass++; else {fail++;
                System.out.println("FAIL large fills height en="+en+" content="+ch);}
            double ch2=WidgetSize.contentHeightDp(WidgetSize.LARGE,en,320,190);
            if(ch2<=190&&ch2>=160) pass++; else {fail++;
                System.out.println("FAIL large190 fills height en="+en+" content="+ch2);}
        }
        // تواقيت الإنجليزية في الكبير ثلاثة أسطر (المغرب والعشاء
        // في الثالث) وحدّ التخطيط ستة فلا تُقصّ
        eq("times en large lines 1.29",WidgetSize.timesLines(WidgetSize.LARGE,true,320,
            WidgetSize.fitScale(WidgetSize.LARGE,true,320,220)),3);
        // 1.25: لا سطر يُخفى أبدًا، وكل الأسطر لها حجم في كل تخطيط
        eq("countdown shown tiny",WidgetSize.showCountdown(WidgetSize.SMALL,70,40)?1:0,1);
        for(int size:new int[]{WidgetSize.SMALL,WidgetSize.MEDIUM,WidgetSize.LARGE})
            for(int line=0;line<4;line++)
                if(WidgetSize.lineSp(size,line)>0) pass++;
                else {fail++;System.out.println("FAIL lineSp "+size+"/"+line);}
        eq("countdown shown small wide",WidgetSize.showCountdown(WidgetSize.SMALL,320,85)?1:0,1);
        eq("countdown shown medium",WidgetSize.showCountdown(WidgetSize.MEDIUM,320,110)?1:0,1);
        // 1.27: آخر سطر أكبر قليلًا باللغتين بطلب Hilal، وكل
        // الأسطر ظاهرة كاملة بلا قص عند التصغير (فحوص الملاءمة أعلاه)
        eq("times nominal small 1.31",WidgetSize.lineSp(WidgetSize.SMALL,WidgetSize.TIMES),13);
        eq("times nominal medium 1.31",WidgetSize.lineSp(WidgetSize.MEDIUM,WidgetSize.TIMES),14);
        eq("times nominal large 1.31",WidgetSize.lineSp(WidgetSize.LARGE,WidgetSize.TIMES),15);
        // في حجم لقطة Hilal المصغّر: العربية 5←6 على سطر واحد،
        // والإنجليزية 8←9
        eq("times ar screenshot 1.27",WidgetSize.timesSp(WidgetSize.SMALL,false,
            WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)),6);
        eq("times ar screenshot one line 1.27",
            WidgetSize.timesLines(WidgetSize.SMALL,false,320,
            WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)),1);
        eq("times en screenshot 1.31",WidgetSize.timesSp(WidgetSize.SMALL,true,
            WidgetSize.fitScale(WidgetSize.SMALL,true,320,85)),8);
        // وفي الكبير الطويل يكبر آخر سطر مع بقية الأسطر (1.29)
        eq("times ar large full 1.31",WidgetSize.timesSp(WidgetSize.LARGE,false,
            WidgetSize.fitScale(WidgetSize.LARGE,false,320,220)),15);
        eq("times en large full 1.31",WidgetSize.timesSp(WidgetSize.LARGE,true,
            WidgetSize.fitScale(WidgetSize.LARGE,true,320,220)),18);
        eq("times en medium full 1.27",WidgetSize.timesSp(WidgetSize.MEDIUM,true,
            WidgetSize.fitScale(WidgetSize.MEDIUM,true,320,140)),12);
        // 1.30: مدى الحجم أوسع (40×40 إلى 600×600) وكل الأسطر
        // تلائم أي حجم بينهما بلا قص: مسح ارتفاعات وعروض كثيرة
        eq("min resize w 1.30",WidgetSize.MIN_RESIZE_W,40);
        eq("min resize h 1.30",WidgetSize.MIN_RESIZE_H,40);
        eq("max resize w 1.30",WidgetSize.MAX_RESIZE_W,600);
        eq("max resize h 1.30",WidgetSize.MAX_RESIZE_H,600);
        for(int w:new int[]{120,170,250,320,400})
          for(int h=50;h<=400;h+=25) for(boolean en:new boolean[]{false,true}){
            int size=WidgetSize.layoutFor(w,h);
            double ch=WidgetSize.contentHeightDp(size,en,w,h);
            if(ch<=h+2) pass++; else {fail++;
                System.out.println("FAIL sweep "+w+"x"+h+" en="+en+" content="+ch);}
          }
        // ولا فراغ سفلي زائد في الأحجام الطويلة باللغتين
        for(int h:new int[]{210,280,380}) for(boolean en:new boolean[]{false,true}){
            int size=WidgetSize.layoutFor(320,h);
            double ch=WidgetSize.contentHeightDp(size,en,320,h);
            if(ch>=h*(h>300?0.70:0.82)) pass++; else {fail++;
                System.out.println("FAIL sweep fills 320x"+h+" en="+en+" content="+ch);}
        }
        System.out.println("WidgetSizeTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
