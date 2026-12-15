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
        // 1.43: فراغ سطر بعد العدّاد الإنجليزي وحده يدخل في
        // الملاءمة فتصغر الخطوط قليلًا في المتوسط (0.95)
        if(WidgetSize.fitScale(WidgetSize.MEDIUM,true,320,140)>0.9
            &&WidgetSize.fitScale(WidgetSize.MEDIUM,true,320,140)<1.0) pass++;
        else {fail++;System.out.println("FAIL medium en clock gap scale");}
        if(WidgetSize.EN_CLOCK_GAP==0.45) pass++;
        else {fail++;System.out.println("FAIL en clock gap");}
        // 1.29: الكبير الطويل تُكبَّر أسطره لتمتلئ بلا فراغ سفلي
        // زائد (لقطة Hilal: فراغ كبير أسفل الودجت الإنجليزي
        // والمغرب والعشاء مقصوصتين بحدّ سطرين في تخطيط الكبير)
        // 1.32: بهامش الأمان ومعامل الارتفاع الأكبر لا تتجاوز
        // العربية الاسمية في الكبير الطويل، لكن محتواها يملأ
        // الارتفاع (فحص المحتوى أدناه) بلا قص لآخر سطر
        if(WidgetSize.fitScale(WidgetSize.LARGE,false,320,220)>0.9) pass++;
        else {fail++;System.out.println("FAIL large ar fills");}
        if(WidgetSize.fitScale(WidgetSize.LARGE,true,320,220)>1.15) pass++; // 1.43: مع فراغ العدّاد
        else {fail++;System.out.println("FAIL large en fills");}
        for(boolean en:new boolean[]{false,true}){
            double ch=WidgetSize.contentHeightDp(WidgetSize.LARGE,en,320,220);
            if(ch<=220&&ch>=200) pass++; else {fail++;
                System.out.println("FAIL large fills height en="+en+" content="+ch);}
            double ch2=WidgetSize.contentHeightDp(WidgetSize.LARGE,en,320,190);
            if(ch2<=190&&ch2>=170) pass++; else {fail++;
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
        eq("times nominal small 1.27",WidgetSize.lineSp(WidgetSize.SMALL,WidgetSize.TIMES),12);
        eq("times nominal medium 1.27",WidgetSize.lineSp(WidgetSize.MEDIUM,WidgetSize.TIMES),12);
        eq("times nominal large 1.27",WidgetSize.lineSp(WidgetSize.LARGE,WidgetSize.TIMES),13);
        // في حجم لقطة Hilal المصغّر: العربية على سطر واحد،
        // و1.42 بمعايرة المعامل المقاس صار آخر سطر عربيًا 6
        // وإنجليزيًا 9 بلا قص عند الحجم المتوسط العريض
        eq("times ar screenshot 1.46",WidgetSize.timesSp(WidgetSize.SMALL,false,
            WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)),5);
        eq("times ar screenshot one line 1.27",
            WidgetSize.timesLines(WidgetSize.SMALL,false,320,
            WidgetSize.fitScale(WidgetSize.SMALL,false,320,85)),1);
        eq("times en screenshot 1.43",WidgetSize.timesSp(WidgetSize.SMALL,true,
            WidgetSize.fitScale(WidgetSize.SMALL,true,320,85)),8);
        // وفي الكبير الطويل يكبر آخر سطر مع بقية الأسطر (1.29)
        eq("times ar large full 1.46",WidgetSize.timesSp(WidgetSize.LARGE,false,
            WidgetSize.fitScale(WidgetSize.LARGE,false,320,220)),12);
        eq("times en large full 1.43",WidgetSize.timesSp(WidgetSize.LARGE,true,
            WidgetSize.fitScale(WidgetSize.LARGE,true,320,220)),16);
        eq("times en medium full 1.27",WidgetSize.timesSp(WidgetSize.MEDIUM,true,
            WidgetSize.fitScale(WidgetSize.MEDIUM,true,320,140)),12);
        // 1.32: لقطة Hilal عند الحجم المتوسط العريض — سطر المغرب
        // والعشاء مقصوص أسفل الودجت. المحتوى الآن بهامش واضح
        // تحت الارتفاع في حجمي اللقطة التقريبيين باللغتين
        for(int[] d:new int[][]{{320,166},{352,195}}) for(boolean en:new boolean[]{false,true}){
            int size=WidgetSize.layoutFor(d[0],d[1]);
            double ch=WidgetSize.contentHeightDp(size,en,d[0],d[1]);
            if(ch<=d[1]-6) pass++; else {fail++;
                System.out.println("FAIL 1.32 headroom "+d[0]+"x"+d[1]+" en="+en+" content="+ch);}
        }
        // 1.42: في مستوى حجم لقطة Hilal الكبير (~220x210)
        // فراغ واسع حول كلمات صغيرة؛ بمعايرة معامل ارتفاع
        // السطر وعرض الحرف العربي على المقاس في اللقطة تكبر
        // الكلمات والأرقام لتملأ الفراغ باللغتين بلا قص:
        // المحتوى يملأ أكثر من 85% من الارتفاع ولا يتجاوزه،
        // والعدّاد العربي 39 بدل نحو 32 قبل المعايرة
        for(boolean en:new boolean[]{false,true}){
            double ch=WidgetSize.contentHeightDp(WidgetSize.LARGE,en,220,210);
            if(ch<=210&&ch>=178) pass++; else {fail++;
                System.out.println("FAIL 1.42 screenshot fills en="+en+" content="+ch);}
        }
        eq("clock ar screenshot 1.46",WidgetSize.scaledSp(
            WidgetSize.clockSp(WidgetSize.LARGE,false),
            WidgetSize.fitScale(WidgetSize.LARGE,false,220,210),false),37);
        // 1.46: في حجم لقطة Hilal الحالي (~260x191) بقيت
        // حروف آخر سطر عربي مقصوصة بعد 1.45، فخطوط العربية
        // أصغر قليلًا (العدّاد 33 وآخر سطر 10) والمحتوى
        // بهامش واضح تحت الارتفاع، والإنجليزي كما هو
        eq("clock ar current 1.46",WidgetSize.scaledSp(
            WidgetSize.clockSp(WidgetSize.LARGE,false),
            WidgetSize.fitScale(WidgetSize.LARGE,false,260,191),false),33);
        eq("times ar current 1.46",WidgetSize.timesSp(WidgetSize.LARGE,false,
            WidgetSize.fitScale(WidgetSize.LARGE,false,260,191)),10);
        if(WidgetSize.contentHeightDp(WidgetSize.LARGE,false,260,191)<=191-10) pass++;
        else {fail++;System.out.println("FAIL 1.46 ar headroom current");}
        eq("times ar screenshot lines 1.42",WidgetSize.timesLines(
            WidgetSize.LARGE,false,220,
            WidgetSize.fitScale(WidgetSize.LARGE,false,220,210)),2);
        // 1.44: مستطيل «المتبقي» الشفاف بحواف صغيرة جدًا:
        // حشوه صغير متناسب مع الخط ومحسوب في الملاءمة،
        // فعرضه لا يفيض في أي حجم ولا يقصّ الأسطر المجاورة
        if(WidgetSize.COUNTDOWN_RECT_HPAD==0.45
            &&WidgetSize.COUNTDOWN_RECT_VPAD==0.12) pass++;
        else {fail++;System.out.println("FAIL 1.44 countdown rect padding");}
        for(int w=140;w<=400;w+=20) for(int h=55;h<=400;h+=35)
            for(boolean en:new boolean[]{false,true}){
                int size=WidgetSize.layoutFor(w,h);
                double rectW=WidgetSize.countdownNominalWidth(size,en)
                    *WidgetSize.fitScale(size,en,w,h);
                double availW=Math.max(40,w-(size==WidgetSize.SMALL?8
                    :size==WidgetSize.MEDIUM?12:24));
                if(rectW<=availW+0.001) pass++; else {fail++;
                    System.out.println("FAIL 1.44 rect width "+w+"x"+h
                        +" en="+en+" rect="+rectW+" avail="+availW);}
            }
        // 1.47: الفراغ أسفل الودجت العربي مساوٍ لفراغه في
        // الأعلى بطلب Hilal بعدما كبر الأسفل برفع 1.46:
        // الحشو العربي مناصفةً بين الأعلى والأسفل في
        // الأحجام كلها والمحتوى متمركز، والمجموع ثابت
        // وخطوط 1.46 كما هي فآخر سطر كامل (فحوص الملاءمة
        // والهامش أعلاه)، والإنجليزي كما هو
        int[][] arPad={{4,4,4,4},{6,6,6,6},{12,12,12,12}};
        int[][] enPad={{4,2,4,6},{6,4,6,8},{12,8,12,16}};
        for(int size=0;size<3;size++){
            if(java.util.Arrays.equals(
                WidgetSize.rootPaddingDp(size,false),arPad[size])) pass++;
            else {fail++;System.out.println("FAIL 1.47 ar root padding size="+size);}
            if(java.util.Arrays.equals(
                WidgetSize.rootPaddingDp(size,true),enPad[size])) pass++;
            else {fail++;System.out.println("FAIL 1.47 en root padding size="+size);}
            int[] ap=WidgetSize.rootPaddingDp(size,false);
            int[] ep=WidgetSize.rootPaddingDp(size,true);
            if(ap[1]==ap[3]&&ap[1]+ap[3]==ep[1]+ep[3]
                &&ap[0]==ep[0]&&ap[2]==ep[2]) pass++;
            else {fail++;System.out.println("FAIL 1.47 padding equal/total size="+size);}
        }
        // مسح أحجام كثيرة باللغتين، ومع حجم خط نظام أكبر
        // (fontScale 1.15 و1.3: الملاءمة على الأبعاد الفعّالة
        // كما في PrayerWidget، والمحتوى المرسوم لا يفيض)
        for(int w=140;w<=400;w+=20) for(int h=55;h<=400;h+=5)
            for(boolean en:new boolean[]{false,true}){
                int size=WidgetSize.layoutFor(w,h);
                double ch=WidgetSize.contentHeightDp(size,en,w,h);
                if(ch<=h) pass++; else {fail++;
                    System.out.println("FAIL 1.32 sweep "+w+"x"+h+" en="+en+" content="+ch);}
                for(double fs:new double[]{1.15,1.3}){
                    int ew=(int)Math.round(w/fs), eh=(int)Math.round(h/fs);
                    double rendered=WidgetSize.contentHeightDp(size,en,ew,eh)*fs;
                    if(rendered<=h) pass++; else {fail++;
                        System.out.println("FAIL 1.32 sweep fs"+fs+" "+w+"x"+h+" en="+en+" rendered="+rendered);}
                }
            }
        System.out.println("WidgetSizeTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
