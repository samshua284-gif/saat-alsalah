package com.saat.alsalah;

/** اختيار تخطيط الودجت بحسب حجمه الفعلي على الشاشة الرئيسية. */
public final class WidgetSize {
    public static final int SMALL=0, MEDIUM=1, LARGE=2;
    // 1.30: مدى تغيير حجم الودجت أوسع بطلب Hilal (كان لا يجد
    // إلا حجمان الصغير والكبير): أصغر حد 40×40 وأكبر حد
    // 600×600 في widget_info، وكل الأسطر تلائم أي حجم بينهما
    // بلا قص ولا فراغ؛ درجات السحب نفسها يفرضها مشغّل
    // الشاشة الرئيسية بشبكته فلا يملك التطبيق تصغيرها
    public static final int MIN_RESIZE_W=40,MIN_RESIZE_H=40;
    public static final int MAX_RESIZE_W=600,MAX_RESIZE_H=600;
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
        // 1.31: نظام هاتف Hilal يسمح بحجمين فقط للودجت، فعادت
        // الكتابة لوضعها الطبيعي الكبير لتملأ الفراغات بلا تصغير زائد
        if(size==SMALL) return en?23:30;
        if(size==MEDIUM) return en?29:38;
        return en?35:46;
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
        if(size==SMALL) return line==HIJRI?13:line==NEXT?17:line==COUNTDOWN?14:13;
        if(size==MEDIUM) return line==HIJRI?15:line==NEXT?20:line==COUNTDOWN?16:14;
        return line==HIJRI?16:line==NEXT?22:line==COUNTDOWN?18:15;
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
        if(en) return Math.max(3,(int)Math.ceil(nominal*scale));
        return scaledSp(nominal,scale,false);
    }
    static int paddingDp(int size){ return size==SMALL?8:size==MEDIUM?12:20; }
    /** لا سطر يُخفى أبدًا (1.25 بطلب Hilal) */
    public static boolean showCountdown(int size,int w,int h){ return true; }
    // 1.26: نجح التصغير في الإنجليزية ولم يظهر كاملًا في العربية
    // (لقطة Hilal: «المتبقي» مقصوص وتواقيت اليوم غير ظاهرة) لأن
    // ارتفاع سطر الخط العربي على هاتفه أكبر بكثير من اللاتيني:
    // صعوده ونزوله واسعان ولو أُلغي حشو الخط، فمعامل 1.22 الذي
    // ناسب الإنجليزية قلّل ارتفاع الأسطر العربية فلم تُصغَّر بما
    // يكفي وقُصّ أسفلها. للعربية معامل متحفظ 1.62، وتقريب
    // أحجامها لأسفل لا لأقرب عدد حتى لا يفيض مجموعها بعد التقريب.
    // 1.31: المعامل المتحفظ 1.62 للعربية منع القص عند التصغير
    // الصغير لكنه صغّر الكبير أكثر من اللازم فبقي فراغ سفلي
    // واسع (لقطة Hilal)؛ فصار بحسب الحجم: متحفظ في الصغير
    // حيث وقع القص، وطبيعي في الكبير حتى تمتلئ الكتابة
    static double lineFactor(int size,boolean en){
        if(en) return size==SMALL?1.22:size==MEDIUM?1.18:1.14;
        return size==SMALL?1.58:size==MEDIUM?1.42:1.30;
    }
    /** أسطر تواقيت اليوم عند التفافها في العرض الفعلي:
     *  1.28 كل صلاة وحدة لا تنفصل، فيُحسب الالتفاف بتعبئة
     *  الوحدات الست لا بسيلان النص، حتى لا يزيد سطر غير محسوب
     *  فيُقصّ أسفل الودجت عند التصغير */
    public static int timesLines(int size,boolean en,int w,double scale){
        double availW=Math.max(40,w-paddingDp(size));
        double font=timesSp(size,en,scale);
        double charW=(en?0.54:0.48)*font;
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
    /** نسبة الأسطر لتلائم الحجم الفعلي: تصغير عند ضيقه،
     *  وتكبير عند طوله حتى يمتلئ بلا فراغ سفلي زائد (1.29:
     *  في ودجت Hilal الإنجليزي الكبير فراغ كبير في الأسفل،
     *  وكانت المغرب والعشاء مقصوصتين بحدّ سطرين في تخطيط
     *  الكبير فصار الحدّ ستة أسطر في التخطيطات كلها) */
    public static double fitScale(int size,boolean en,int w,int h){
        double availH=Math.max(16,h-paddingDp(size)-2);
        double availW=Math.max(40,w-paddingDp(size));
        double scale=1.0;
        for(int i=0;i<6;i++)
            scale=Math.min(scale,availH/(nominalSum(size,en,w,scale)*lineFactor(size,en)));
        double clockRowW=clockSp(size,en)*3.1+amPmSp(size,en)*1.4+6;
        scale=Math.min(scale,availW/clockRowW);
        scale=Math.min(scale,availW/(lineSp(size,NEXT)*10.0));
        scale=Math.min(scale,availW/(lineSp(size,HIJRI)*11.0));
        // بعد تقريب الأحجام لأعداد صحيحة قد يفيض المجموع،
        // فنصغّر حتى يلائم المجموع المقرّب نفسه الارتفاع الفعلي
        for(int i=0;i<10;i++){
            double height=roundedSum(size,en,w,scale)*lineFactor(size,en);
            if(height<=availH||scale<=0.12) break;
            scale*=availH/height*0.98;
        }
        if(scale<1.0) return Math.max(0.12,scale);
        // الحجم يكفي الاسمية ويزيد: نكبّر كل الأسطر معًا بأكبر
        // نسبة تلائم الارتفاع والعرض معًا (بحث ثنائي، لأن عدد
        // أسطر التواقيت يقفز مع الحجم فلا تكفي نسبة واحدة)،
        // بهامش أمان صغير حتى لا يُقصّ شيء على الهاتف
        double lo=1.0,hi=1.8;
        for(int i=0;i<24;i++){
            double mid=(lo+hi)/2;
            boolean fits=roundedSum(size,en,w,mid)*lineFactor(size,en)<=availH*0.99
                &&clockRowW*mid<=availW
                &&lineSp(size,NEXT)*10.0*mid<=availW
                &&lineSp(size,HIJRI)*11.0*mid<=availW;
            if(fits) lo=mid; else hi=mid;
        }
        return lo;
    }
    public static int scaledSp(int nominal,double scale){
        return scaledSp(nominal,scale,true);
    }
    public static int scaledSp(int nominal,double scale,boolean en){
        if(en) return Math.max(3,(int)Math.round(nominal*scale));
        return Math.max(3,(int)Math.floor(nominal*scale));
    }
    /** الارتفاع التقديري للمحتوى بعد التصغير، للاختبار */
    public static double contentHeightDp(int size,boolean en,int w,int h){
        double sc=fitScale(size,en,w,h);
        return roundedSum(size,en,w,sc)*lineFactor(size,en)+paddingDp(size);
    }
    /** حرف ص/م أو AM/PM جانب العدّاد، يصغر معه في الإنجليزية بالنسبة نفسها */
    public static int amPmSp(int size,boolean en){
        if(size==SMALL) return en?15:18;
        if(size==MEDIUM) return en?18:24;
        return en?21:28;
    }
}
