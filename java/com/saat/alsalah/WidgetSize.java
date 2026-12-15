package com.saat.alsalah;

/** اختيار تخطيط الودجت بحسب حجمه الفعلي على الشاشة الرئيسية. */
public final class WidgetSize {
    public static final int SMALL=0, MEDIUM=1, LARGE=2;
    private WidgetSize(){}
    public static int layoutFor(int minWidthDp,int minHeightDp){
        if(minHeightDp<100||minWidthDp<170) return SMALL;
        if(minHeightDp<175) return MEDIUM;
        return LARGE;
    }
    /** حجم عدّاد ساعة الودجت: في الإنجليزية أصغر قليلًا منه في العربية
     *  (1.15: بدا كبيرًا في لقطة Hilal؛ 1.21: صُغّر قليلًا أخرى مع
     *  الصفر البادئ «06:13»)، ويُضبط صراحة في كل تحديث
     *  حتى يعود لحجمه العربي عند الرجوع للعربية */
    public static int clockSp(int size,boolean en){
        if(size==SMALL) return en?20:26;
        if(size==MEDIUM) return en?26:34;
        return en?31:40;
    }
    // 1.25: كل المعلومات في كل الأحجام — العدّاد والهجري والمدينة
    // والقادمة والمتبقي وتواقيت الصلوات كلها — بلا إخفاء أي سطر؛
    // كانت تخطيطات الصغير/المتوسط بلا سطرَي الهجري/التواقيت أصلًا
    // فاختفت عند التصغير ولو صغُرت الخطوط (لقطة Hilal).
    // تُصغَّر كل الأسطر بنسبة واحدة تلائم الحجم الفعلي بلا قص.
    public static final int HIJRI=0,NEXT=1,COUNTDOWN=2,TIMES=3;
    /** الحجم الاسمي لأسطر المعلومات في كل تخطيط
     *  (1.27: آخر سطر، تواقيت الصلوات، أكبر قليلًا باللغتين
     *  بطلب Hilal: 11←12 في الصغير والمتوسط و12←13 في الكبير) */
    public static int lineSp(int size,int line){
        if(size==SMALL) return line==HIJRI?12:line==NEXT?15:line==COUNTDOWN?13:12;
        if(size==MEDIUM) return line==HIJRI?13:line==NEXT?17:line==COUNTDOWN?14:12;
        return line==HIJRI?14:line==NEXT?18:line==COUNTDOWN?15:13;
    }
    /** حجم آخر سطر بعد التصغير: العربية بتقريبها لأسفل كما في
     *  1.26 فتكسب درجة من الاسمي الأكبر (5←6 في حجم لقطة Hilal
     *  وعلى سطر واحد)، والإنجليزية تُقرَّب لأعلى حتى تكسب درجتها
     *  أيضًا (8←9 في الحجم نفسه)؛ ويدخل هذا الحجم نفسه في حساب
     *  الملاءمة فلا يُقصّ أي سطر */
    public static int timesSp(int size,boolean en,double scale){
        int nominal=lineSp(size,TIMES);
        // 1.29: عند تكبير الخطوط لملء ودجت طويل يكبر آخر سطر
        // معها أيضًا، لا يبقى على الاسمي فيبقى الفراغ أسفله
        if(en) return Math.max(3,(int)Math.ceil(nominal*scale)); // 1.32: حدّ أدنى 3 كالعربية حتى تلائم أصغر الأحجام بلا قص
        return scaledSp(nominal,scale,false);
    }
    static int paddingDp(int size){ return size==SMALL?8:size==MEDIUM?12:24; }
    // 1.45: في حجم لقطة Hilal الكبير حروف آخر سطر عربي
    // لا تظهر كاملة عند الحافة السفلية، وحلّه الرفع للأعلى
    // قليلًا فقط في العربي. يُنقل جزء من الحشو العلوي إلى
    // السفلي فيرتفع المحتوى العربي وحده مع بقاء مجموع
    // الحشو كما هو، فلا تتغير الإنجليزية أبدًا.
    // 1.46: بقيت الحروف مقصوصة كما كانت بعد 1.45، لأن
    // المحتوى متمركز عموديًا فلا يزيحه نقل الحشو إلا
    // نصف مقداره. الرفع كان إلى أقصاه (الحشو العلوي
    // العربي صفر في الأحجام كلها) مع تصغير خطوط العربية
    // قليلًا بمعامل ارتفاع أتحفظ أدناه، فظهر آخر سطر
    // كاملًا في حجمه الحالي وكل الأحجام.
    // 1.47: صار الفراغ أسفل الودجت العربي أكبر من فراغه
    // في الأعلى (لقطة Hilal) فطلب مساواتهما، فصار الحشو
    // العربي مناصفةً بين الأعلى والأسفل.
    // 1.48: بمناصفة 1.47 صار فراغ الأعلى بصريًا أكبر من
    // الأسفل في لقطة Hilal، لأن حروف أول سطر عربي تجلس
    // أسفل صندوق سطرها. يُرفع المحتوى العربي قليلًا عن
    // المناصفة (الكبير حشوه 9/15 بدل 12/12 فيرتفع نحو
    // 3dp) حتى يتساوى الفراغان بصريًا في حجمه الحالي،
    // ومجموع الحشو وخطوط 1.46 كما هما فآخر سطر كامل
    // الحروف وكل الأسطر ظاهرة في كل الأحجام. الإنجليزي
    // كما هو.
    public static int[] rootPaddingDp(int size,boolean en){
        int side=size==SMALL?4:size==MEDIUM?6:12;
        int top=size==SMALL?2:size==MEDIUM?4:8;
        int bottom=size==SMALL?6:size==MEDIUM?8:16;
        if(!en){
            top=size==SMALL?3:size==MEDIUM?4:9;
            bottom=size==SMALL?5:size==MEDIUM?8:15;
        }
        return new int[]{side,top,side,bottom};
    }
    /** لا سطر يُخفى أبدًا (1.25 بطلب Hilal) */
    public static boolean showCountdown(int size,int w,int h){ return true; }
    // 1.26: نجح التصغير في الإنجليزية ولم يظهر كاملًا في العربية
    // (لقطة Hilal: «المتبقي» مقصوص وتواقيت اليوم غير ظاهرة) لأن
    // ارتفاع سطر الخط العربي على هاتفه أكبر بكثير من اللاتيني:
    // صعوده ونزوله واسعان ولو أُلغي حشو الخط، فمعامل 1.22 الذي
    // ناسب الإنجليزية قلّل ارتفاع الأسطر العربية فلم تُصغَّر بما
    // يكفي وقُصّ أسفلها. للعربية معامل متحفظ، وتقريب أحجامها
    // لأسفل لا لأقرب عدد حتى لا يفيض مجموعها بعد التقريب.
    // 1.32: عند الحجم المتوسط العريض قُصّ سطر المغرب والعشاء
    // أسفل الودجت (لقطة Hilal) فالمعاملان السابقان (عربي 1.62
    // وإنجليزي 1.22) ما زالا يقلّلان ارتفاع السطر الفعلي على
    // هاتفه؛ رُفعا إلى 1.76 و1.28 مع هامش أمان في fitScale،
    // بلا تكبير أي خط اسمي وبلا مساس بحدود تغيير الحجم.
    // 1.42: في حجم لقطة Hilal الكبير بقي فراغ واسع حول كلمات
    // وأرقام صغيرة وطلب تكبيرها لتملأ الفراغ. قياس اللقطة
    // نفسها (مسافات الأسطر الفعلية) يعطي معامل ارتفاع عربيًا
    // نحو 1.40 لا 1.76 — فبعد حساب fontScale في 1.32 صار
    // المعامل المتحفظ وحده يصغّر الخطوط بلا حاجة. أُعيدت
    // معايرته إلى 1.50 (هامش فوق المقاس، مع هامش 3% في
    // fitScale) والإنجليزي إلى 1.20، فتكبر الكلمات والأرقام
    // في كل الأحجام بلا قص أي سطر.
    // 1.43: طلب Hilal فراغ سطر بعد عدّاد التوقيت الإنجليزي
    // وحده كالظاهر في العربي، وبقية الأسطر كما هي — فراغ
    // العربية بعد عدّادها من ارتفاع سطر خطها وعدّادها الأكبر.
    // يُضاف فراغ علوي قبل سطر الهجري مقداره 0.45 من حجم خط
    // العدّاد الإنجليزي (PrayerWidget) ويدخل في معامل
    // الملاءمة (1.33 يغطيه في كل الأحجام) فتصغر الخطوط
    // قليلًا ويحلّ الفراغ محلّها بلا قص أي سطر.
    public static final double EN_CLOCK_GAP=0.45;
    // 1.44: سطر «المتبقي» أكثر شفافية وموضوع في مستطيل
    // شفاف بحواف صغيرة جدًا (استدارة 3dp فقط بطلب Hilal،
    // حتى لا يزاحم الأسطر المجاورة ولا يقصّها). حشو المستطيل
    // صغير ومتناسب مع خط السطر ويدخل في حساب الملاءمة
    // ارتفاعًا وعرضًا، فلا يقصّ المستطيل أي سطر في أي حجم.
    public static final double COUNTDOWN_RECT_HPAD=0.45;
    public static final double COUNTDOWN_RECT_VPAD=0.12;
    // 1.46: معامل العربية 1.50 لم يكفِ على هاتف Hilal —
    // بقيت حروف آخر سطر مقصوصة بعد رفع 1.45 — فصار 1.66
    // تصغّر به خطوط العربية قليلًا (~10%) في كل الأحجام،
    // والإنجليزية على معاملها كما هي
    static double lineFactor(boolean en){ return en?1.33:1.66; }
    /** أسطر تواقيت اليوم عند التفافها في العرض الفعلي:
     *  1.28 كل صلاة وحدة لا تنفصل، فيُحسب الالتفاف بتعبئة
     *  الوحدات الست لا بسيلان النص، حتى لا يزيد سطر غير محسوب
     *  فيُقصّ أسفل الودجت عند التصغير */
    public static int timesLines(int size,boolean en,int w,double scale){
        double availW=Math.max(40,w-paddingDp(size));
        double font=timesSp(size,en,scale);
        // 1.42: عرض الحرف العربي المقاس في لقطة Hilal نحو
        // 0.29 من حجم الخط لا 0.48، فكان الحساب يفترض سطر
        // تواقيت إضافيًا فيصغّر كل الأسطر؛ 0.34 هامش فوق
        // المقاس حتى لا يلتف سطر غير محسوب فيُقصّ
        double charW=(en?0.54:0.34)*font;
        int[] units=en?new int[]{13,16,14,12,16,13}
                       :new int[]{13,14,13,13,14,14};
        int lines=1; double lineW=0;
        for(int u:units){
            double unitW=u*charW;
            double sep=lineW>0?1.5*charW:0;
            if(lineW>0&&lineW+sep+unitW>availW){ lines++; lineW=unitW; }
            else lineW+=sep+unitW;
        }
        return Math.max(1,Math.min(6,lines));
    }
    private static double nominalSum(int size,boolean en,int w,double scale){
        return Math.max(clockSp(size,en),amPmSp(size,en))
            +lineSp(size,HIJRI)+lineSp(size,NEXT)+lineSp(size,COUNTDOWN)
            +timesLines(size,en,w,scale)*lineSp(size,TIMES);
    }
    private static double roundedSum(int size,boolean en,int w,double scale){
        return Math.max(scaledSp(clockSp(size,en),scale,en),
                scaledSp(amPmSp(size,en),scale,en))
            +scaledSp(lineSp(size,HIJRI),scale,en)
            +scaledSp(lineSp(size,NEXT),scale,en)
            +scaledSp(lineSp(size,COUNTDOWN),scale,en)
            +timesLines(size,en,w,scale)*timesSp(size,en,scale);
    }
    // ارتفاع حشو مستطيل «المتبقي» وحده (1.44)، خارج معامل
    // ارتفاع السطر لأنه حشو فعلي لا ارتفاع خط
    private static double countdownRectExtraNominal(int size,double scale){
        return 2*COUNTDOWN_RECT_VPAD*lineSp(size,COUNTDOWN)*scale;
    }
    private static double countdownRectExtraRounded(int size,boolean en,double scale){
        return 2*COUNTDOWN_RECT_VPAD
            *scaledSp(lineSp(size,COUNTDOWN),scale,en);
    }
    private static double roundedHeight(int size,boolean en,int w,double scale){
        return roundedSum(size,en,w,scale)*lineFactor(en)
            +countdownRectExtraRounded(size,en,scale);
    }
    // عرض سطر «المتبقي» الاسمي مع حشو مستطيله الجانبي، حتى
    // لا يفيض المستطيل عرضًا في الودجت الضيق فيُقصّ النص
    public static double countdownNominalWidth(int size,boolean en){
        double textUnits=en?11.9:9.2;
        return lineSp(size,COUNTDOWN)*(textUnits+2*COUNTDOWN_RECT_HPAD);
    }
    /** نسبة الأسطر لتلائم الحجم الفعلي: تصغير عند ضيقه،
     *  وتكبير عند طوله حتى يمتلئ بلا فراغ سفلي زائد (1.29:
     *  في ودجت Hilal الإنجليزي الكبير فراغ كبير في الأسفل،
     *  وكانت المغرب والعشاء مقصوصتين بحدّ سطرين في تخطيط
     *  الكبير فصار الحدّ ستة أسطر في التخطيطات كلها) */
    public static double fitScale(int size,boolean en,int w,int h){
        double availH=Math.max(16,h-paddingDp(size)-2);
        // 1.32: هامش أمان 3% من الارتفاع المتاح لا يُملأ أبدًا،
        // يمتص فرق ارتفاع السطر الفعلي عن التقدير على الهاتف
        // حتى لا يُقصّ آخر سطر (المغرب والعشاء) عند أي حجم
        double targetH=availH*0.97;
        double availW=Math.max(40,w-paddingDp(size));
        double scale=1.0;
        for(int i=0;i<6;i++)
            scale=Math.min(scale,targetH/(nominalSum(size,en,w,scale)*lineFactor(en)
                +countdownRectExtraNominal(size,scale)));
        double clockRowW=clockSp(size,en)*3.1+amPmSp(size,en)*1.4+6;
        scale=Math.min(scale,availW/clockRowW);
        scale=Math.min(scale,availW/(lineSp(size,NEXT)*11.0));
        scale=Math.min(scale,availW/(lineSp(size,HIJRI)*12.0));
        scale=Math.min(scale,availW/countdownNominalWidth(size,en));
        // بعد تقريب الأحجام لأعداد صحيحة قد يفيض المجموع،
        // فنصغّر حتى يلائم المجموع المقرّب نفسه الارتفاع الفعلي
        for(int i=0;i<10;i++){
            double height=roundedHeight(size,en,w,scale);
            if(height<=targetH||scale<=0.12) break;
            scale*=targetH/height*0.98;
        }
        if(scale<1.0) return Math.max(0.12,scale);
        // الحجم يكفي الاسمية ويزيد: نكبّر كل الأسطر معًا بأكبر
        // نسبة تلائم الارتفاع والعرض معًا (بحث ثنائي، لأن عدد
        // أسطر التواقيت يقفز مع الحجم فلا تكفي نسبة واحدة)،
        // بهامش أمان صغير حتى لا يُقصّ شيء على الهاتف
        double lo=1.0,hi=1.6;
        for(int i=0;i<24;i++){
            double mid=(lo+hi)/2;
            boolean fits=roundedHeight(size,en,w,mid)<=targetH
                &&clockRowW*mid<=availW
                &&lineSp(size,NEXT)*11.0*mid<=availW
                &&lineSp(size,HIJRI)*12.0*mid<=availW
                &&countdownNominalWidth(size,en)*mid<=availW;
            if(fits) lo=mid; else hi=mid;
        }
        return lo;
    }
    public static int scaledSp(int nominal,double scale){
        return scaledSp(nominal,scale,true);
    }
    public static int scaledSp(int nominal,double scale,boolean en){
        if(en) return Math.max(3,(int)Math.round(nominal*scale)); // 1.32: كأعلاه
        return Math.max(3,(int)Math.floor(nominal*scale));
    }
    /** الارتفاع التقديري للمحتوى بعد التصغير، للاختبار */
    public static double contentHeightDp(int size,boolean en,int w,int h){
        double sc=fitScale(size,en,w,h);
        return roundedHeight(size,en,w,sc)+paddingDp(size);
    }
    /** حرف ص/م أو AM/PM جانب العدّاد، يصغر معه في الإنجليزية بالنسبة نفسها */
    public static int amPmSp(int size,boolean en){
        if(size==SMALL) return en?13:16;
        if(size==MEDIUM) return en?16:21;
        return en?18:24;
    }
}
