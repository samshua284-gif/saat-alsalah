package com.saat.alsalah;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.location.*;
import android.media.AudioManager;
import android.os.*;
import android.util.TypedValue;
import android.text.*;
import android.text.style.ForegroundColorSpan;
import android.text.style.MetricAffectingSpan;
import android.text.style.RelativeSizeSpan;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
    /** الأبيض الثلجي لحرفَي «ص»/«م» في لوحة التطبيق (1.15؛ الإنجليزية ٢٤ ساعة بلا حرف في 1.17) */
    static final int SNOW_WHITE=0xFFFFFAFA;
    /** الكحلي الغامق لشاشة عرض التوقيت العلوي خلف أرقامه الزرقاء الفاتحة (1.39) */
    static final int CLOCK_DARK_NAVY=0xFF0B1D3A;
    /** أحمر أرقام التوقيت والتاريخ لا يتغير في كل السمات (1.36) */
    static final int LED_RED=0xFFFF2A2A;
    /** أزرق فاتح أرقام الساعة العلوية (1.38: الأصفر غير متوافق) */
    static final int CLOCK_LIGHT_BLUE=0xFFADD8E6;
    /** ذهبي أرقام التاريخ الهجري كاللون الظاهر في صورة Hilal (1.39) */
    static final int HIJRI_GOLD=0xFFCD9C20;
    /** أصفر كتابة الإعدادات بدل البني الفاتح (1.16) */
    static final String SETTINGS_YELLOW="#FFD400";
    private Prefs prefs;
    private TextView clockTv,hijriTv,dateTv,nextTv,countTv,cityTv;
    private boolean en=false;
    private final TextView[] timeTvs=new TextView[6];
    private final LinearLayout[] rows=new LinearLayout[6];
    private Button adhanBtn,sampleBtn,gpsBtn,settingsBtn;
    private TextView ayahTrTv,appNameTv,footerTv;
    private final TextView[] prayerNameTvs=new TextView[6],otherNameTvs=new TextView[6];
    private ScrollView scrollView; private LinearLayout boardView;
    private final java.util.List<TextView> inkViews=new ArrayList<>(),
        accentViews=new ArrayList<>(), mutedViews=new ArrayList<>(), ledViews=new ArrayList<>();
    private EditText latField,lngField;
    private LocationManager locMgr; private LocationListener locListener;
    private boolean locating=false, registeringThemes=true;
    // 1.76: جيل جلب الاسم — طلب جديد بإحداثيات جديدة يبدأ فورًا
    // ولا يُسقَط لأن جلبًا سابقًا جارٍ، ونتائج الجيل القديم تُلغى
    private static final java.util.concurrent.atomic.AtomicInteger
        nameGen=new java.util.concurrent.atomic.AtomicInteger();
    private static volatile String refiningKey=null;
    private static final java.util.concurrent.ConcurrentHashMap<
        HttpURLConnection,Integer> activeConns=
        new java.util.concurrent.ConcurrentHashMap<>();
    // 1.61: تغيير اللغة داخل الإعدادات يبقى فيها لا يخرج لواجهة التطبيق
    private boolean reopenSettings=false;
    private String pendingLat,pendingLng;
    private int pendingMethod=-1,pendingAsr=-1,pendingScrollY=0;
    private final Runnable locTimeout=()->finishLocate(null,true);
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable ticker=new Runnable(){
        @Override public void run(){ refresh(); handler.postDelayed(this,1000); }
    };

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=new Prefs(this);
        // 1.59: الواجهة بدأت، فمزامنة المداخل مؤجلة حتى مغادرتها
        AppLocale.foregroundStarted();
        AppLocale.sync(this,prefs.lang);
        en=Lang.isEn(prefs.lang);
        if(b!=null&&b.getBoolean("reopenSettings",false)){
            reopenSettings=true;
            pendingLat=b.getString("pendingLat");
            pendingLng=b.getString("pendingLng");
            pendingMethod=b.getInt("pendingMethod",-1);
            pendingAsr=b.getInt("pendingAsr",-1);
        }
        getWindow().getDecorView().setLayoutDirection(
            en?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL);
        ScrollView scroll=new ScrollView(this); scrollView=scroll;
        LinearLayout board=new LinearLayout(this); boardView=board;
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(18),dp(22),dp(18),dp(22));

        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);
        blp.setMargins(dp(12),dp(12),dp(12),dp(12));
        scroll.addView(board,blp);

        // زخرفان متناظران حول الآية: صف أفقي بعلامة يمين الآية وعلامة
        // يسارها بعرضين متساويين، فلا تنزل إحداهما أسفل الآية عند التفافها
        LinearLayout ayahRow=new LinearLayout(this);
        ayahRow.setOrientation(LinearLayout.HORIZONTAL);
        ayahRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView ayahRight=text("❁",17,"#7A4A16",true);
        TextView ayah=text("﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾",
            17,"#7A4A16",true);
        TextView ayahLeft=text("❁",17,"#7A4A16",true);
        ayahRow.addView(ayahRight,new LinearLayout.LayoutParams(dp(28),-2));
        ayahRow.addView(ayah,new LinearLayout.LayoutParams(0,-2,1));
        ayahRow.addView(ayahLeft,new LinearLayout.LayoutParams(dp(28),-2));
        board.addView(ayahRow);
        ayahTrTv=text(Lang.ayahTranslation(true),13,"#7A4A16",false);
        ayahTrTv.setVisibility(en?View.VISIBLE:View.GONE);
        board.addView(ayahTrTv);
        appNameTv=text(Lang.appName(en),30,"#8A5A2B",true); board.addView(appNameTv);
        // اسم المدينة بارز في اللوحة كما في الودجت، لا صغيرًا خافتًا
        cityTv=text("",24,"#8A5A2B",true); board.addView(cityTv);
        hijriTv=led(24); board.addView(hijriTv);
        dateTv=text("",16,"#8A5A2B",true); board.addView(dateTv);
        // 1.35: شاشة التوقيت الحقيقي العلوي أصغر بعض الشيء بطلب Hilal
        // (48 بدل 58) باللغتين، وحرف «ص»/«م» باقٍ جانبها أصغر منه
        clockTv=led(48);
        // 1.20: سطر واحد بتصغير تلقائي حتى يظهر حرف «ص»/«م» العربي
        // كاملًا جانب التوقيت العلوي الكبير بلا قص ولا التفاف
        clockTv.setSingleLine(true);
        // 1.37: التوقيت موسّط في شاشته
        // 1.38: مزاح قليلًا لليسار عن الوسط بحشو أيمن أكبر
        clockTv.setGravity(Gravity.CENTER);
        clockTv.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        clockTv.setPadding(dp(8),dp(4),dp(40),dp(4));
        clockTv.setAutoSizeTextTypeUniformWithConfiguration(
            28,48,1,TypedValue.COMPLEX_UNIT_SP);
        board.addView(clockTv);
        nextTv=text("",21,"#5C3A10",true); board.addView(nextTv);
        countTv=text("",18,"#8A5A2B",true); board.addView(countTv);
        board.addView(spacer(10));

        for(int i=0;i<6;i++){
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(6),dp(5),dp(6),dp(5));
            TextView ar=text(Lang.prayerName(i,en),22,"#4A2E14",true); prayerNameTvs[i]=ar;
            ar.setGravity(Gravity.CENTER);
            // 1.18: اسم الصلاة سطر واحد بتصغير تلقائي فلا يلتف Maghrib
            // على سطرين (Maghri/b) في اللوحة الإنجليزية
            ar.setSingleLine(true);
            ar.setAutoSizeTextTypeUniformWithConfiguration(
                14,22,1,TypedValue.COMPLEX_UNIT_SP);
            // 1.15/1.16: عدّاد التوقيت أصغر (24 بدل 30) في اللغتين حتى
            // يظهر حرف الصباح/المساء العربي كاملًا جانبه لا مقصوصًا
            // («ص»/«م»؛ والإنجليزية ٢٤ ساعة بلا حرف)، مع تصغير تلقائي
            // وحشو أضيق
            timeTvs[i]=led(24);
            timeTvs[i].setSingleLine(true);
            timeTvs[i].setPadding(dp(2),dp(4),dp(2),dp(4));
            timeTvs[i].setAutoSizeTextTypeUniformWithConfiguration(
                14,24,1,TypedValue.COMPLEX_UNIT_SP);
            TextView other=text(Lang.prayerNameOther(i,en),16,"#7A4A16",false); otherNameTvs[i]=other;
            other.setGravity(Gravity.CENTER);
            other.setSingleLine(true);
            other.setAutoSizeTextTypeUniformWithConfiguration(
                12,16,1,TypedValue.COMPLEX_UNIT_SP);
            row.addView(ar,new LinearLayout.LayoutParams(0,-2,1.0f));
            row.addView(timeTvs[i],new LinearLayout.LayoutParams(0,-2,1.55f));
            row.addView(other,new LinearLayout.LayoutParams(0,-2,0.95f));
            rows[i]=row; board.addView(row);
        }
        board.addView(spacer(14));
        LinearLayout btns=new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        Button settings=new Button(this); settingsBtn=settings; settings.setText(Lang.settingsBtn(en));
        settings.setOnClickListener(v->showSettings());
        adhanBtn=new Button(this);
        adhanBtn.setOnClickListener(v->toggleAdhan());
        btns.addView(settings,new LinearLayout.LayoutParams(0,-2,1));
        btns.addView(adhanBtn,new LinearLayout.LayoutParams(0,-2,1));
        board.addView(btns);
        sampleBtn=new Button(this);
        sampleBtn.setOnClickListener(v->{
            if(AdhanService.playing) AdhanService.stop(this);
            else AdhanService.start(this,Lang.sampleTitle(en));
        });
        board.addView(sampleBtn,new LinearLayout.LayoutParams(-1,-2));
        footerTv=text(Lang.footer(en),13,"#7A4A16",false); board.addView(footerTv);
        registeringThemes=false;
        applyTheme();
        setContentView(scroll);
        if(reopenSettings) handler.post(this::showSettings);
        AlarmReceiver.scheduleTick(this);
        AlarmReceiver.scheduleAdhan(this);
        PrayerWidget.updateAll(this);
        LocationReceiver.register(this);
        // 1.55: اسم عام محفوظ («موقعي») لإحداثيات بلد آخر أُدخلت قبل هذه
        // النسخة: محاولة ترميز عكسي واحدة عند الفتح فيظهر اسم الموقع
        // دون إعادة إدخال، وإن فشلت بقي الاسم العام بلا اختراع
        if((ReverseName.isGeneric(prefs.city)
                &&ReverseName.isGeneric(CityName.manualName(prefs.lat,prefs.lng)))
                ||ReverseName.needsName(prefs.city,prefs.cityEn,en)
                ||ReverseName.needsRefine(prefs.city,prefs.cityEn)||prefs.nameVer<76)
            refineCityName(prefs.lat,prefs.lng,
                prefs.city!=null&&prefs.city.endsWith("(GPS)"));
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        out.putBoolean("reopenSettings",reopenSettings);
        out.putString("pendingLat",pendingLat);
        out.putString("pendingLng",pendingLng);
        out.putInt("pendingMethod",pendingMethod);
        out.putInt("pendingAsr",pendingAsr);
    }
    @Override protected void onStart(){ super.onStart();
        AppLocale.foregroundStarted(); }
    @Override protected void onStop(){ super.onStop();
        // 1.59: مغادرة حقيقية لا إعادة إنشاء لتغيير اللغة: الآن تُطبَّق
        // مزامنة الاسم والمعاينة المؤجلة، فلا يخرج التطبيق عند التغيير
        if(!isChangingConfigurations())
            AppLocale.foregroundStopped(this,new Prefs(this).lang); }
    @Override protected void onResume(){ super.onResume(); prefs=new Prefs(this); handler.post(ticker);
        // 1.72: اسم محافظة واسعة محفوظ يُعاد جلبه عند كل عودة
        // للتطبيق لا عند إنشائه وحده، فعودة من الخلفية بعد فشل
        // جلب سابق تشفيه دون إعادة إدخال الإحداثيات
        if(ReverseName.isGeneric(prefs.city)
                ||ReverseName.needsRefine(prefs.city,prefs.cityEn)||prefs.nameVer<76)
            refineCityName(prefs.lat,prefs.lng,
                prefs.city!=null&&prefs.city.endsWith("(GPS)")); }
    @Override protected void onPause(){ super.onPause(); handler.removeCallbacks(ticker);
        if(locating) finishLocate(null,false); }

    private void refresh(){
        // إعادة قراءة المحفوظ كل نبضة: التحديث التلقائي عند الانتقال يكتب
        // المدينة والإحداثيات من خارج التطبيق، فينعكس في اللوحة وهي مفتوحة
        prefs=new Prefs(this);
        if(Lang.isEn(prefs.lang)!=en){ en=Lang.isEn(prefs.lang); recreate(); return; }
        Calendar cal=Calendar.getInstance();
        double[] t=prefs.timesFor(cal);
        long now=System.currentTimeMillis();
        long[] next=prefs.nextPrayer(now);
        int idx=(int)next[0];
        cityTv.setText(prefs.displayCity(en));
        hijriTv.setText(Prefs.hijri(cal,en));
        dateTv.setText(Lang.gregorian(cal,en));
        clockTv.setText(panelClockText(cal));
        Calendar nc=Calendar.getInstance(); nc.setTimeInMillis(next[1]);
        double nh=nc.get(Calendar.HOUR_OF_DAY)+nc.get(Calendar.MINUTE)/60.0;
        nextTv.setText(Lang.nextPrayer(Lang.prayerName(idx,en),Lang.fmtTime(nh,en),en));
        countTv.setText(Lang.remainingLabel(Prefs.remaining(next[1]-now,en),en));
        for(int i=0;i<6;i++){
            timeTvs[i].setText(timeText(t[i]));
            GradientDrawable rowBg=new GradientDrawable();
            rowBg.setCornerRadius(dp(12));
            Themes th=Themes.of(prefs.theme);
            if(i==idx){ rowBg.setColor(th.highlightBg);
                        rowBg.setStroke(dp(2),th.highlightStroke); }
            else rowBg.setColor(Color.TRANSPARENT);
            rows[i].setBackground(rowBg);
        }
        adhanBtn.setText(Lang.adhanBtn(prefs.adhan,en));
        sampleBtn.setText(Lang.sampleBtn(AdhanService.playing,en));
        // أزرار الصوت أثناء الأذان على قناة المنبّه لا الوسائط،
        // وحارس الخدمة يعيد الحجم المثبّت فورًا إن خُفّض
        setVolumeControlStream(AdhanService.playing
            ?AudioManager.STREAM_ALARM:AudioManager.USE_DEFAULT_STREAM_TYPE);
    }
    /** توقيت الصلاة في اللوحة: حرف الصباح/المساء بحجم أصغر جانب التوقيت على سطر
     *  واحد وباللون الأبيض الثلجي (1.15؛ 1.14 كان بحجم التوقيت فيلتف
     *  تحته ويعرض صف الصلاة، ثم قُصّ حرفاه فصغُر العدّاد نفسه) */
    private CharSequence timeText(double hours){
        String[] p=Lang.fmtTimeParts(hours,en);
        if(p[1].isEmpty()) return p[0];
        SpannableString s=new SpannableString(p[0]+" "+p[1]);
        s.setSpan(new RelativeSizeSpan(0.55f),p[0].length()+1,s.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(SNOW_WHITE),p[0].length()+1,s.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }
    /** التوقيت العلوي الكبير المباشر (1.20): إنجليزيًا ٢٤ ساعة بلا حرف،
     *  وعربيًا ١٢ ساعة وحرف «ص»/«م» أصغر جانبه بالأبيض الثلجي على
     *  شاشته الكحلية الغامقة (1.39؛ يقع يسار التوقيت في الاتجاه العربي) */
    private CharSequence panelClockText(Calendar cal){
        String[] p=Lang.panelClockParts(cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),cal.get(Calendar.SECOND),en);
        if(p[1].isEmpty()) return p[0];
        SpannableString s=new SpannableString(p[0]+" "+p[1]);
        s.setSpan(new RelativeSizeSpan(0.55f),p[0].length()+1,s.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        s.setSpan(new ForegroundColorSpan(SNOW_WHITE),p[0].length()+1,s.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        // 1.36: حرف «ص»/«م» مرتفع قليلًا ليوازي التوقيت لا أسفله
        s.setSpan(new RaiseSpan(),p[0].length()+1,s.length(),
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return s;
    }
    /** يرفع الحرف قليلًا عن خط الأساس ليوازي أرقام التوقيت (1.36) */
    private static final class RaiseSpan extends MetricAffectingSpan {
        @Override public void updateMeasureState(TextPaint p){ shift(p); }
        @Override public void updateDrawState(TextPaint p){ shift(p); }
        private void shift(TextPaint p){
            p.baselineShift-=(int)(p.getTextSize()*0.22f);
        }
    }
    private void toggleAdhan(){
        prefs.adhan=!prefs.adhan; prefs.save();
        if(prefs.adhan&&Build.VERSION.SDK_INT>=33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
        AlarmReceiver.scheduleAdhan(this);
        Toast.makeText(this,prefs.adhan?Lang.adhanOnToast(en)
            :Lang.adhanOffToast(en),Toast.LENGTH_SHORT).show();
        refresh();
    }
    /** مصفاة لصق الإحداثيات (1.54): الكتابة حرفًا حرفًا تمر كما هي،
     *  أما النص الملصق دفعة واحدة فيُنظَّف: رقمان يوزَّعان على الحقلين
     *  (الأول لخط العرض والثاني لخط الطول أيًّا كان الحقل الملصق فيه)،
     *  ورقم واحد يدخل نظيفًا. */
    private InputFilter pasteFilter(EditText self,EditText other,boolean selfIsLat){
        return (source,start,end,dest,dstart,dend)->{
            if(end-start<=1) return null;
            String text=source.subSequence(start,end).toString();
            String[] pair=CoordInput.pair(text);
            if(pair!=null){
                String otherText=selfIsLat?pair[1]:pair[0];
                self.post(()->other.setText(otherText));
                return selfIsLat?pair[0]:pair[1];
            }
            String single=CoordInput.single(text);
            return single!=null?single:"";
        };
    }
    /** 1.63: لغة اللوحة خلف الإعدادات تُبدَّل في مكانها بلا إعادة
     *  إنشاء الشاشة، فلا يظهر إطار وسيط عند تبديل اللغة. */
    private void applyLanguageToBoard(){
        getWindow().getDecorView().setLayoutDirection(
            en?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL);
        if(ayahTrTv!=null) ayahTrTv.setVisibility(en?View.VISIBLE:View.GONE);
        if(appNameTv!=null) appNameTv.setText(Lang.appName(en));
        for(int i=0;i<6;i++){
            if(prayerNameTvs[i]!=null) prayerNameTvs[i].setText(Lang.prayerName(i,en));
            if(otherNameTvs[i]!=null) otherNameTvs[i].setText(Lang.prayerNameOther(i,en));
        }
        if(settingsBtn!=null) settingsBtn.setText(Lang.settingsBtn(en));
        if(footerTv!=null) footerTv.setText(Lang.footer(en));
        refresh();
    }
    private void showSettings(){ showSettings(false); }
    private void showSettings(boolean noAnim){
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(8));
        EditText latEt=new EditText(this); latEt.setHint(Lang.latHint(en)); latEt.setText(pendingLat!=null?pendingLat:String.valueOf(prefs.lat));
        EditText lngEt=new EditText(this); lngEt.setHint(Lang.lngHint(en)); lngEt.setText(pendingLng!=null?pendingLng:String.valueOf(prefs.lng));
        latEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
            |android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        lngEt.setInputType(latEt.getInputType());
        // 1.54: اللصق يعمل في الحقلين — لصق «خط العرض، خط الطول»
        // في أي حقل يوزّع الرقمين على الحقلين، ولصق رقم واحد ينظّفه
        // (أرقام عربية مشرقية وفواصل) بدل أن تحذفه مصفاة الأرقام.
        latEt.setLongClickable(true); lngEt.setLongClickable(true);
        latEt.setSelectAllOnFocus(true); lngEt.setSelectAllOnFocus(true);
        latEt.setFilters(new InputFilter[]{pasteFilter(latEt,lngEt,true)});
        lngEt.setFilters(new InputFilter[]{pasteFilter(lngEt,latEt,false)});
        Spinner methodSp=new Spinner(this);
        String[] mn=new String[PrayerCalc.METHODS.length];
        for(int i=0;i<mn.length;i++)mn[i]=Lang.methodName(i,en);
        methodSp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,mn));
        methodSp.setSelection(pendingMethod>=0?pendingMethod:prefs.method);
        Spinner asrSp=new Spinner(this);
        asrSp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
            Lang.asrOptions(en)));
        asrSp.setSelection(pendingAsr>=0?pendingAsr:(prefs.asrFactor==2?1:0));
        latField=latEt; lngField=lngEt;
        // مربعات السمات الملوّنة بلا تسميات، كحُلّة الكتاب
        LinearLayout squares=new LinearLayout(this);
        squares.setOrientation(LinearLayout.HORIZONTAL);
        final View[] sq=new View[Themes.COUNT];
        for(int i=0;i<Themes.COUNT;i++){
            final int idx=i;
            View v=new View(this); sq[i]=v;
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);
            lp.setMargins(dp(4),dp(6),dp(4),dp(6));
            v.setLayoutParams(lp);
            v.setOnClickListener(x->{
                prefs.theme=idx; prefs.save();
                applyTheme(); paintSquares(sq); refresh();
                PrayerWidget.updateAll(this);
            });
            squares.addView(v);
        }
        paintSquares(sq);
        // خيار اللغة: العربية جانب الإنجليزية، يطبق فورًا على التطبيق والودجت
        TextView langLabelTv=label(Lang.languageLabel());
        form.addView(langLabelTv);
        Spinner langSp=new Spinner(this);
        langSp.setAdapter(new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_dropdown_item,Lang.languageOptions()));
        langSp.setSelection(prefs.lang);
        form.addView(langSp);
        form.addView(squares);
        gpsBtn=new Button(this);
        gpsBtn.setText(Lang.gpsBtn(locating,en));
        gpsBtn.setEnabled(!locating);
        gpsBtn.setOnClickListener(v->startLocate());
        form.addView(gpsBtn);
        TextView gpsNoteTv=text(Lang.gpsNote(en),13,SETTINGS_YELLOW,false);
        form.addView(gpsNoteTv);
        CheckBox autoCb=new CheckBox(this);
        autoCb.setText(Lang.autoLoc(en));
        autoCb.setTextSize(16); autoCb.setChecked(prefs.autoLoc);
        autoCb.setOnCheckedChangeListener((v,checked)->setAutoLoc(checked,autoCb));
        form.addView(autoCb);
        TextView autoNoteTv=text(Lang.autoLocNote(en),13,SETTINGS_YELLOW,false);
        form.addView(autoNoteTv);
        // منزلق حجم صوت الأذان: يُضبط ويُثبَّت من التطبيق منفصلًا عن حجم صوت الهاتف
        final TextView volLabel=label(Lang.volumeLabel(prefs.adhanVolume,en));
        form.addView(volLabel);
        SeekBar volBar=new SeekBar(this);
        volBar.setMax(AdhanVolume.MAX);
        volBar.setProgress(AdhanVolume.clamp(prefs.adhanVolume));
        volBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            @Override public void onProgressChanged(SeekBar bar,int progress,boolean fromUser){
                prefs.adhanVolume=AdhanVolume.clamp(progress);
                prefs.save();
                volLabel.setText(Lang.volumeLabel(prefs.adhanVolume,en));
                AdhanService.applyLiveVolume(MainActivity.this);
            }
            @Override public void onStartTrackingTouch(SeekBar bar){}
            @Override public void onStopTrackingTouch(SeekBar bar){}
        });
        form.addView(volBar);
        TextView volNoteTv=text(Lang.volumeNote(en),13,SETTINGS_YELLOW,false);
        form.addView(volNoteTv);
        TextView manualLabelTv=label(Lang.manualCoords(en));
        form.addView(manualLabelTv); form.addView(latEt); form.addView(lngEt);
        TextView methodLabelTv=label(Lang.methodLabel(en));
        form.addView(methodLabelTv); form.addView(methodSp);
        TextView asrLabelTv=label(Lang.asrLabel(en));
        form.addView(asrLabelTv); form.addView(asrSp);
        // 1.54: نموذج الإعدادات في تمرير، فلا يختفي موضع الإحداثيات
        // خلف الكيبورد الرقمي؛ وعند لمس حقل يُمرَّر إليه فوق الكيبورد.
        ScrollView settingsScroll=new ScrollView(this);
        settingsScroll.setFillViewport(true);
        settingsScroll.addView(form);
        for(EditText field:new EditText[]{latEt,lngEt})
            field.setOnFocusChangeListener((v,has)->{
                if(has) settingsScroll.postDelayed(()->
                    settingsScroll.smoothScrollTo(0,
                        Math.max(0,field.getTop()-dp(70))),350);
            });
        AlertDialog settingsDialog=new AlertDialog.Builder(this)
            .setTitle(Lang.settingsTitle(en)).setView(settingsScroll)
            .setPositiveButton(Lang.save(en),(d,w)->{
                try{
                    double la=Double.parseDouble(latEt.getText().toString().trim());
                    double ln=Double.parseDouble(lngEt.getText().toString().trim());
                    // الإحداثيات تُحفظ float فتُقارن بها: مقارنة double الدقيقة
                    // كانت تمسح اسم المدينة إلى «موقعي» عند كل حفظ بعد تحديد
                    // الموقع. وإن تغيّرت يدويًا سُمّيت أقرب مدينة معروفة.
                    boolean changed=(float)la!=(float)prefs.lat
                        ||(float)ln!=(float)prefs.lng;
                    if(changed) prefs.city=CityName.manualName(la,ln);
                    prefs.lat=la; prefs.lng=ln;
                    prefs.method=methodSp.getSelectedItemPosition();
                    prefs.asrFactor=asrSp.getSelectedItemPosition()==1?2:1;
                    prefs.save();
                    AlarmReceiver.scheduleAdhan(this);
                    PrayerWidget.updateAll(this);
                    refresh();
                    // 1.55: إحداثيات يدوية لبلد آخر كانت تبقى «موقعي» لأن
                    // التسمية من قائمة مدن عُمان وحدها؛ الترميز العكسي
                    // أونلاين عند الإدخال يسمّي الموقع ويحفظه للوحة
                    // والودجت دون اتصال بعدها، وبلا اختراع إن فشل
                    if(changed||ReverseName.isGeneric(prefs.city)
                            ||ReverseName.needsName(prefs.city,prefs.cityEn,en)
                            ||ReverseName.needsRefine(prefs.city,prefs.cityEn)||prefs.nameVer<76)
                        refineCityName(la,ln,false);
                }catch(Exception e){
                    Toast.makeText(this,Lang.checkCoords(en),Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton(Lang.cancel(en),null).create();
        // النافذة تنكمش مع الكيبورد بدل أن يغطيها (1.54)
        if(settingsDialog.getWindow()!=null){
            settingsDialog.getWindow().setSoftInputMode(
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            // 1.63: تبديل اللغة داخل الإعدادات بلا حركة نافذة، فلا اهتزاز
            if(noAnim) settingsDialog.getWindow().setWindowAnimations(0);
        }
        settingsDialog.show();
        // 1.65: عرض ثابت لنافذة الإعدادات حتى لا يتغير مقاسها
        // عند تبديل اللغة فيهتز المشهد (بلاغ Hilal: الاهتزاز باقٍ)
        if(settingsDialog.getWindow()!=null){
            int w=Math.min(dp(420),(int)(getResources().getDisplayMetrics()
                .widthPixels*0.92f));
            settingsDialog.getWindow().setLayout(w,
                WindowManager.LayoutParams.WRAP_CONTENT);
        }
        // 1.65: نصوص الإعدادات تُبدَّل لغتها في مكانها — لا إغلاق
        // ولا إعادة فتح للنافذة، فلا اهتزاز ولا وميض للوحة خلفها.
        // كان إغلاقها وإعادة فتحها في الدورة نفسها (1.63) ما يزال
        // يهتز عند سامسونج كما بلّغ Hilal.
        final Runnable relabelSettings=()->{
            int dir=en?View.LAYOUT_DIRECTION_LTR:View.LAYOUT_DIRECTION_RTL;
            form.setLayoutDirection(dir);
            settingsScroll.setLayoutDirection(dir);
            if(settingsDialog.getWindow()!=null)
                settingsDialog.getWindow().getDecorView().setLayoutDirection(dir);
            settingsDialog.setTitle(Lang.settingsTitle(en));
            langLabelTv.setText(Lang.languageLabel());
            gpsBtn.setText(Lang.gpsBtn(locating,en));
            gpsNoteTv.setText(Lang.gpsNote(en));
            autoCb.setText(Lang.autoLoc(en));
            autoNoteTv.setText(Lang.autoLocNote(en));
            volLabel.setText(Lang.volumeLabel(prefs.adhanVolume,en));
            volNoteTv.setText(Lang.volumeNote(en));
            manualLabelTv.setText(Lang.manualCoords(en));
            latEt.setHint(Lang.latHint(en));
            lngEt.setHint(Lang.lngHint(en));
            methodLabelTv.setText(Lang.methodLabel(en));
            int mSel=methodSp.getSelectedItemPosition();
            String[] mn2=new String[PrayerCalc.METHODS.length];
            for(int i=0;i<mn2.length;i++)mn2[i]=Lang.methodName(i,en);
            methodSp.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,mn2));
            methodSp.setSelection(mSel);
            asrLabelTv.setText(Lang.asrLabel(en));
            int aSel=asrSp.getSelectedItemPosition();
            asrSp.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                Lang.asrOptions(en)));
            asrSp.setSelection(aSel);
            Button pos=settingsDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            if(pos!=null) pos.setText(Lang.save(en));
            Button neg=settingsDialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if(neg!=null) neg.setText(Lang.cancel(en));
        };
        if(pendingScrollY>0){ final int y=pendingScrollY;
            settingsScroll.post(()->settingsScroll.scrollTo(0,y)); }
        reopenSettings=false; pendingLat=null; pendingLng=null;
        pendingMethod=-1; pendingAsr=-1; pendingScrollY=0;
        langSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            @Override public void onItemSelected(AdapterView<?> parent,View view,int pos,long id){
                if(pos==prefs.lang) return;
                prefs.lang=Lang.clamp(pos); prefs.save();
                en=Lang.isEn(prefs.lang);
                // 1.65: البقاء في الإعدادات بلا اهتزاز — النصوص
                // تُبدَّل في مكانها، والنافذة لا تُغلق ولا تُعاد،
                // وقيم النموذج وموضع التمرير كما هما بطبيعتهما.
                applyLanguageToBoard();
                relabelSettings.run();
                AppLocale.sync(MainActivity.this,prefs.lang);
                PrayerWidget.updateAll(MainActivity.this);
                // 1.68: اسم مكان بلد آخر محفوظ بلغة واحدة: تبديل
                // اللغة يجلب اسم اللغة الجديدة فيظهر في اللوحة
                // والودجت بها، لا يبقى بلغة إدخاله
                if(ReverseName.isGeneric(prefs.city)
                        ||ReverseName.needsName(prefs.city,prefs.cityEn,en)
                        ||ReverseName.needsRefine(prefs.city,prefs.cityEn)||prefs.nameVer<76)
                    refineCityName(prefs.lat,prefs.lng,
                        prefs.city!=null&&prefs.city.endsWith("(GPS)"));
            }
            @Override public void onNothingSelected(AdapterView<?> parent){}
        });
    }
    // ---- تحديد الموقع GPS: لقطة واحدة تُحفظ، لا تتبع مستمر ----
    private boolean hasLocPermission(){
        return checkSelfPermission("android.permission.ACCESS_FINE_LOCATION")
                ==android.content.pm.PackageManager.PERMISSION_GRANTED
            ||checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")
                ==android.content.pm.PackageManager.PERMISSION_GRANTED;
    }
    private void startLocate(){
        if(locating) return;
        if(!hasLocPermission()){
            requestPermissions(new String[]{
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_COARSE_LOCATION"},21);
            return;
        }
        beginLocate();
    }
    private CheckBox autoCheck;
    private void setAutoLoc(boolean on,CheckBox cb){
        autoCheck=cb;
        if(!on){
            prefs.autoLoc=false; prefs.save();
            LocationReceiver.unregister(this);
            Toast.makeText(this,Lang.autoLocOffToast(en),Toast.LENGTH_SHORT).show();
            return;
        }
        if(!hasLocPermission()){
            requestPermissions(new String[]{
                "android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_COARSE_LOCATION"},22);
            return;
        }
        enableAutoLoc();
    }
    private void enableAutoLoc(){
        prefs.autoLoc=true; prefs.save();
        LocationReceiver.register(this);
        if(Build.VERSION.SDK_INT>=29&&checkSelfPermission(
                "android.permission.ACCESS_BACKGROUND_LOCATION")
                !=android.content.pm.PackageManager.PERMISSION_GRANTED){
            new AlertDialog.Builder(this).setTitle(Lang.bgTitle(en))
                .setMessage(Lang.bgMsg(en))
                .setPositiveButton(Lang.requestPerm(en),(d,w)->requestPermissions(
                    new String[]{"android.permission.ACCESS_BACKGROUND_LOCATION"},23))
                .setNegativeButton(Lang.notNow(en),null).show();
        }else Toast.makeText(this,
            Lang.autoLocOnToast(en),Toast.LENGTH_LONG).show();
    }
    @Override public void onRequestPermissionsResult(int code,String[] perms,int[] res){
        super.onRequestPermissionsResult(code,perms,res);
        if(code==22){
            if(hasLocPermission()) enableAutoLoc();
            else{
                if(autoCheck!=null) autoCheck.setChecked(false);
                new AlertDialog.Builder(this).setTitle(Lang.locPermDeniedTitle(en))
                    .setMessage(Lang.autoLocDeniedMsg(en))
                    .setPositiveButton(Lang.ok(en),null).show();
            }
            return;
        }
        if(code==23){
            boolean bg=checkSelfPermission("android.permission.ACCESS_BACKGROUND_LOCATION")
                ==android.content.pm.PackageManager.PERMISSION_GRANTED;
            LocationReceiver.register(this);
            Toast.makeText(this,bg?Lang.autoLocBgToast(en):Lang.autoLocFgToast(en),
                Toast.LENGTH_LONG).show();
            return;
        }
        if(code!=21) return;
        if(hasLocPermission()) beginLocate();
        else new AlertDialog.Builder(this).setTitle(Lang.locPermDeniedTitle(en))
            .setMessage(Lang.locDeniedMsg(en))
            .setPositiveButton(Lang.ok(en),null).show();
    }
    private void beginLocate(){
        locMgr=(LocationManager)getSystemService(LOCATION_SERVICE);
        boolean gpsOn=false,netOn=false;
        try{ gpsOn=locMgr.isProviderEnabled(LocationManager.GPS_PROVIDER); }catch(Exception e){}
        try{ netOn=locMgr.isProviderEnabled(LocationManager.NETWORK_PROVIDER); }catch(Exception e){}
        int provider=GpsFix.chooseProvider(gpsOn,netOn);
        if(provider==GpsFix.NONE){
            new AlertDialog.Builder(this).setTitle(Lang.locOffTitle(en))
                .setMessage(Lang.locOffMsg(en))
                .setPositiveButton(Lang.openLocSettings(en),(d,w)->{
                    try{ startActivity(new Intent(
                        android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    }catch(Exception e){}
                }).setNegativeButton(Lang.cancel(en),null).show();
            return;
        }
        Location last=bestLastKnown();
        if(last!=null&&GpsFix.isFresh(last.getLatitude(),last.getLongitude(),
                System.currentTimeMillis()-last.getTime(),last.getAccuracy())){
            applyFix(last,false); return;
        }
        locating=true;
        if(gpsBtn!=null){ gpsBtn.setText(Lang.gpsBtn(true,en)); gpsBtn.setEnabled(false); }
        Toast.makeText(this,Lang.locating(en),Toast.LENGTH_SHORT).show();
        locListener=new LocationListener(){
            @Override public void onLocationChanged(Location l){ finishLocate(l,false); }
            @Override public void onProviderDisabled(String p){}
            @Override public void onProviderEnabled(String p){}
            @Override public void onStatusChanged(String p,int s,Bundle e){}
        };
        try{
            if(gpsOn) locMgr.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,0,0,locListener,Looper.getMainLooper());
            if(netOn) locMgr.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,0,0,locListener,Looper.getMainLooper());
            handler.postDelayed(locTimeout,GpsFix.TIMEOUT_MS);
        }catch(SecurityException e){
            finishLocate(null,false);
            Toast.makeText(this,Lang.noLocPermToast(en),Toast.LENGTH_LONG).show();
        }
    }
    private Location bestLastKnown(){
        Location best=null;
        String[] ps={LocationManager.GPS_PROVIDER,LocationManager.NETWORK_PROVIDER,
                     LocationManager.PASSIVE_PROVIDER};
        for(String p:ps){
            try{
                Location l=locMgr.getLastKnownLocation(p);
                if(l==null||!GpsFix.validCoords(l.getLatitude(),l.getLongitude())) continue;
                long age=System.currentTimeMillis()-l.getTime();
                if(best==null||GpsFix.isBetter(age,l.getAccuracy(),
                        System.currentTimeMillis()-best.getTime(),best.getAccuracy())) best=l;
            }catch(Exception e){}
        }
        return best;
    }
    /** loc!=null: لقطة جديدة. timedOut: انتهى الانتظار. كلاهما لا: إلغاء صامت */
    private void finishLocate(Location loc,boolean timedOut){
        if(!locating&&loc==null) return;
        locating=false;
        handler.removeCallbacks(locTimeout);
        if(locMgr!=null&&locListener!=null){
            try{ locMgr.removeUpdates(locListener); }catch(Exception e){}
        }
        locListener=null;
        if(gpsBtn!=null){ gpsBtn.setText(Lang.gpsBtn(false,en)); gpsBtn.setEnabled(true); }
        if(loc!=null){ applyFix(loc,false); return; }
        if(!timedOut) return;
        Location last=bestLastKnown();
        if(last!=null&&GpsFix.isUsableFallback(last.getLatitude(),last.getLongitude(),
                System.currentTimeMillis()-last.getTime(),last.getAccuracy())){
            applyFix(last,true); return;
        }
        new AlertDialog.Builder(this).setTitle(Lang.locFailTitle(en))
            .setMessage(Lang.locFailMsg(en))
            .setPositiveButton(Lang.ok(en),null).show();
    }
    private void applyFix(Location l,boolean fallback){
        prefs.city=CityName.nearest(l.getLatitude(),l.getLongitude());
        prefs.lat=l.getLatitude(); prefs.lng=l.getLongitude();
        prefs.save();
        if(latField!=null) latField.setText(String.valueOf(prefs.lat));
        if(lngField!=null) lngField.setText(String.valueOf(prefs.lng));
        AlarmReceiver.scheduleAdhan(this);
        PrayerWidget.updateAll(this);
        refresh();
        Toast.makeText(this,Lang.fixToast(fallback,prefs.lat,prefs.lng,en),
            Toast.LENGTH_LONG).show();
        refineCityName(prefs.lat,prefs.lng);
    }
    private void refineCityName(final double lat,final double lng){
        refineCityName(lat,lng,true);
    }
    /** اسم الموقع بالترميز العكسي أونلاين (1.55): Nominatim بلغة التطبيق
     *  أولًا، وGeocoder الهاتف احتياطًا؛ يحدّث الاسم وحده إن بقيت
     *  الإحداثيات كما هي ويحفظه فيعمل بعدها دون اتصال في اللوحة
     *  والودجت. لاحقة (GPS) للقطة الموقع وحدها، لا للإدخال اليدوي.
     *  إن فشل الكل بقي الاسم الحالي («موقعي» أو أقرب مدينة) بلا اختراع. */
    private void refineCityName(final double lat,final double lng,
            final boolean gpsSuffix){
        final boolean enNow=Lang.isEn(prefs.lang);
        // 1.76: تشخيص Hilal — الحفظ الأول بعد الإحداثية يتأخر
        // ظهور الموقع، والحفظ الثاني يُخرجه تلقائيًا. السبب:
        // حارس جلبٍ واحد كان يُسقط طلب الحفظ الأول إن كان جلب
        // المكان السابق جاريًا (يبدأ عند فتح التطبيق)، فلا يبدأ
        // جلب المكان الجديد إلا بحفظ ثانٍ بعد انتهاء السابق.
        // صار الطلب الجديد يبدأ فورًا من الحفظ الأول، ويُلغي
        // الجيل السابق ويفصل اتصالاته، ونتائجه لا تُحفظ.
        final String key=lat+","+lng+","+gpsSuffix+","+enNow;
        final int gen;
        synchronized(MainActivity.class){
            if(key.equals(refiningKey)) return;
            refiningKey=key;
            gen=nameGen.incrementAndGet();
        }
        for(java.util.Map.Entry<HttpURLConnection,Integer> e
                :activeConns.entrySet())
            if(e.getValue()!=gen){
                try{ e.getKey().disconnect(); }catch(Exception ex){}
            }
        new Thread(()->{
          try{
            // 1.75: بلاغ Hilal — الاسم يظهر بنجاح لكن بعد نحو
            // ٣٠ ثانية. كان الجلب متسلسلًا: عربي ثم انتظار ثم
            // إنجليزي، ومرآتا بحث الأقرب تباعًا بمهلة ١٥ ثانية
            // لكلٍّ، فلا يظهر شيء حتى ينتهي الكل. صار الكل
            // بالتوازي: لغة العرض أولًا وتظهر فور وصولها،
            // وGeocoder الهاتف وبحث الأقرب معها، واللغة الأخرى
            // بعدها بثانية احترامًا لخادم الترميز، ومرايا بحث
            // الأقرب تتسابق فأول رد صالح يكفي، بمهلات أقصر.
            for(int attempt=0;attempt<2;attempt++){
                final String[] jsonCur={null},jsonOther={null};
                final String[] nameCur={null},nameOther={null};
                final String[] geoCur={null},nearestJson={null};
                final java.util.concurrent.CountDownLatch first=
                    new java.util.concurrent.CountDownLatch(1);
                Thread nearestThread=new Thread(()->{
                    nearestJson[0]=fetchNearestJson(lat,lng,gen);
                    if(ReverseName.parseNearest(
                            nearestJson[0],lat,lng,enNow)!=null)
                        first.countDown();
                });
                nearestThread.setDaemon(true); nearestThread.start();
                Thread geoThread=new Thread(()->{
                    geoCur[0]=fetchGeocoderName(lat,lng,enNow);
                    if(geoCur[0]!=null) first.countDown();
                });
                geoThread.setDaemon(true); geoThread.start();
                Thread otherThread=new Thread(()->{
                    try{ Thread.sleep(1100); }catch(Exception e){}
                    jsonOther[0]=fetchJson(
                        ReverseName.url(lat,lng,!enNow),5000,8000,gen);
                    nameOther[0]=ReverseName.parse(jsonOther[0],!enNow);
                    if(nameOther[0]==null)
                        nameOther[0]=fetchGeocoderName(lat,lng,!enNow);
                });
                otherThread.setDaemon(true); otherThread.start();
                jsonCur[0]=fetchJson(ReverseName.url(lat,lng,enNow),5000,8000,gen);
                nameCur[0]=ReverseName.parse(jsonCur[0],enNow);
                if(nameCur[0]!=null) first.countDown();
                // أول اسم بلغة العرض يظهر في اللوحة والودجت فورًا،
                // لا انتظار لبقية المصادر ولا للغة الأخرى
                try{ first.await(9,java.util.concurrent.TimeUnit.SECONDS); }
                catch(Exception e){}
                if(gen!=nameGen.get()) return;
                boolean shown=saveSnapshot(lat,lng,gpsSuffix,enNow,
                    jsonCur[0],jsonOther[0],nameCur[0],nameOther[0],
                    geoCur[0],nearestJson[0],false,gen);
                long deadline=System.currentTimeMillis()+10000;
                for(Thread t:new Thread[]{nearestThread,otherThread,geoThread}){
                    long wait=deadline-System.currentTimeMillis();
                    if(wait<=0) break;
                    try{ t.join(wait); }catch(Exception e){}
                }
                // الحفظ الأخير بأفضل ما وصل: أقرب مسمى إن وُجد،
                // وإلا اسم الترميز، باللغتين. بحث الأقرب اكتمل ولو
                // بلا مكان داخل النطاق فلا إعادة جلب عند كل عودة؛
                // إن فشل البحث نفسه بقي nameVer قديمًا فيُعاد عند
                // العودة أو الفتح أو الحفظ أو تبديل اللغة.
                if(gen!=nameGen.get()) return;
                if(saveSnapshot(lat,lng,gpsSuffix,enNow,
                        jsonCur[0],jsonOther[0],nameCur[0],nameOther[0],
                        geoCur[0],nearestJson[0],
                        nearestJson[0]!=null,gen)) return;
                if(shown) return;
                if(attempt==0){
                    try{ Thread.sleep(2000); }catch(Exception e){}
                }
            }
          }finally{
            synchronized(MainActivity.class){
                if(gen==nameGen.get()) refiningKey=null;
            }
          }
        }).start();
    }
    /** أفضل اسم وصل حتى الآن باللغتين وحفظه وعرضه فورًا:
     *  أقرب مسمى أولًا، ثم اسم الترميز العكسي، ثم Geocoder */
    private boolean saveSnapshot(double lat,double lng,boolean gpsSuffix,
            boolean enNow,String jsonCur,String jsonOther,
            String nameCur,String nameOther,String geoCur,
            String nearestJson,boolean searched,int gen){
        String cur=nameCur!=null?nameCur:geoCur;
        String other=nameOther;
        String nearCur=ReverseName.parseNearest(nearestJson,lat,lng,enNow);
        String nearOther=ReverseName.parseNearest(nearestJson,lat,lng,!enNow);
        if(nearCur!=null) cur=ReverseName.compose(
            nearCur,ReverseName.country(jsonCur),enNow);
        if(nearOther!=null) other=ReverseName.compose(
            nearOther,ReverseName.country(jsonOther),!enNow);
        return savePlaceName(lat,lng,gpsSuffix,
            enNow?other:cur,enNow?cur:other,searched,gen);
    }
    /** حفظ اسم مكان وصل، إن بقيت الإحداثيات كما هي، وتحديث
     *  اللوحة والودجت فورًا؛ false إن لا اسم أو تغير المكان */
    private boolean savePlaceName(double lat,double lng,boolean gpsSuffix,
            String nameAr,String nameEn,boolean searched,int gen){
        if(ReverseName.isCountyOnly(nameAr)) nameAr=null;
        if(ReverseName.isCountyOnly(nameEn)) nameEn=null;
        if((nameAr==null||nameAr.trim().isEmpty())
                &&(nameEn==null||nameEn.trim().isEmpty())) return false;
        final String suffix=gpsSuffix?" (GPS)":"";
        final String city=(nameAr!=null&&!nameAr.trim().isEmpty()
            ?nameAr.trim():nameEn.trim())+suffix;
        final String cityEn=nameEn!=null&&!nameEn.trim().isEmpty()
            ?nameEn.trim()+suffix:"";
        final boolean arGiven=nameAr!=null&&!nameAr.trim().isEmpty();
        handler.post(()->{
            if(gen!=nameGen.get()) return;
            Prefs cur=new Prefs(this);
            if((float)cur.lat==(float)lat&&(float)cur.lng==(float)lng){
                // 1.75: عرض لغة واحدة فورًا لا يمسح اسم اللغة
                // الأخرى المحفوظ للمكان نفسه قبل وصوله
                cur.city=!arGiven&&ReverseName.hasArabic(cur.city)
                    &&!ReverseName.isGeneric(cur.city)
                    &&!ReverseName.isCountyOnly(cur.city)?cur.city:city;
                cur.cityEn=cityEn.isEmpty()&&!cur.cityEn.isEmpty()
                    ?cur.cityEn:cityEn;
                if(searched) cur.nameVer=76;
                cur.save(); prefs=cur;
                PrayerWidget.updateAll(this); refresh();
            }
        });
        return true;
    }
    /** اسم الموقع من Geocoder الهاتف بلغة بعينها؛ null عند أي فشل */
    private String fetchGeocoderName(double lat,double lng,boolean enNow){
        if(!Geocoder.isPresent()) return null;
        try{
            java.util.List<Address> list=
                new Geocoder(this,new Locale(enNow?"en":"ar"))
                    .getFromLocation(lat,lng,1);
            if(list!=null&&!list.isEmpty()){
                Address a=list.get(0);
                // 1.72: المحافظة الواسعة قد تأتي اسمًا محليًا أو
                // إداريًا لا في حقل واحد، فتُتخطى في كل الحقول
                // ويُؤخذ الأقرب المسمى ثم المنطقة الأوسع بصدق
                // 1.73: subAdminArea حد إداري واسع باسم بعيد،
                // فلا يُؤخذ؛ المحلية ثم المنطقة الأوسع بصدق
                String[] fields={a.getLocality(),a.getSubLocality(),
                    a.getAdminArea()};
                String place=null;
                for(String f:fields){
                    if(f!=null&&!f.trim().isEmpty()
                            &&!ReverseName.isCountyOnly(f)){ place=f; break; }
                }
                return ReverseName.compose(place,a.getCountryName(),enNow);
            }
        }catch(Exception e){}
        return null;
    }
    /** جلب JSON من رابط؛ null عند أي فشل */
    private String fetchJson(String url,int connectMs,int readMs,int gen){
        if(url==null) return null;
        HttpURLConnection c=null;
        try{
            c=(HttpURLConnection)new URL(url).openConnection();
            activeConns.put(c,gen);
            if(gen!=nameGen.get()) return null;
            c.setConnectTimeout(connectMs); c.setReadTimeout(readMs);
            c.setRequestProperty("User-Agent",
                "SaatAlsalah/1.76 (free offline prayer clock)");
            if(c.getResponseCode()!=200) return null;
            StringBuilder sb=new StringBuilder();
            try(BufferedReader r=new BufferedReader(new InputStreamReader(
                    c.getInputStream(),"UTF-8"))){
                String line;
                while((line=r.readLine())!=null) sb.append(line);
            }
            return sb.toString();
        }catch(Exception e){ return null; }
        finally{ if(c!=null){ activeConns.remove(c); c.disconnect(); } }
    }
    /** 1.73: أقرب مكان مسمى حول الإحداثية (Overpass)؛ الرد واحد
     *  باللغتين فيُجلب مرة ويُقرأ اسم كل لغة منه.
     *  1.74: مرآة احتياطية إن فشل الخادم الأول أو ازدحم، فلا
     *  يبقى المكان بلا اسم لعطل خادم واحد.
     *  1.75: المرايا تتسابق بالتوازي بمهلات أقصر، فلا انتظار
     *  متسلسلًا يبلغ ثلاثين ثانية */
    private String fetchNearestJson(double lat,double lng,int gen){
        // 1.75: المرايا تتسابق بالتوازي وأول رد صالح يكفي،
        // بدل انتظار كل مرآة حتى مهلتها تباعًا
        final java.util.concurrent.atomic.AtomicReference<String> win=
            new java.util.concurrent.atomic.AtomicReference<>();
        final java.util.concurrent.CountDownLatch done=
            new java.util.concurrent.CountDownLatch(1);
        for(final String url:ReverseName.nearestUrls(lat,lng)){
            Thread t=new Thread(()->{
                String json=fetchJson(url,5000,9000,gen);
                if(json!=null&&json.contains("\"elements\"")
                        &&win.compareAndSet(null,json))
                    done.countDown();
            });
            t.setDaemon(true); t.start();
        }
        try{ done.await(10,java.util.concurrent.TimeUnit.SECONDS); }
        catch(Exception e){}
        return win.get();
    }
    /** السمة المختارة في لوحة التطبيق كلها */
    private void applyTheme(){
        Themes th=Themes.of(prefs.theme);
        if(scrollView!=null) scrollView.setBackgroundColor(th.outer);
        if(boardView!=null){
            GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{th.boardTop,th.boardMid,th.boardBot});
            bg.setCornerRadius(dp(26)); bg.setStroke(dp(3),th.boardStroke);
            boardView.setBackground(bg);
        }
        for(TextView t:inkViews) t.setTextColor(th.ink);
        for(TextView t:accentViews) t.setTextColor(th.accent);
        for(TextView t:mutedViews) t.setTextColor(th.muted);
        for(TextView t:ledViews){
            t.setTextColor(th.ledText);
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(th.ledBg); bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1),th.ledStroke);
            t.setBackground(bg);
        }
        // 1.39: شاشة عرض التوقيت العلوي بالكحلي الغامق خلف أرقامه
        // الزرقاء الفاتحة المزاحة قليلًا لليسار، وشاشة عرض التاريخ
        // الهجري بالأبيض الثلجي كما هي وأرقامها بالذهبي CD9C20
        // في كل السمات الأربع
        if(clockTv!=null){
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(CLOCK_DARK_NAVY); bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1),th.ledStroke);
            clockTv.setBackground(bg); clockTv.setTextColor(CLOCK_LIGHT_BLUE);
        }
        if(hijriTv!=null){
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(SNOW_WHITE); bg.setCornerRadius(dp(10));
            bg.setStroke(dp(1),th.ledStroke);
            hijriTv.setBackground(bg); hijriTv.setTextColor(HIJRI_GOLD);
        }
    }
    private void paintSquares(View[] sq){
        for(int i=0;i<sq.length;i++){
            Themes th=Themes.of(i);
            GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{th.swatchTop,th.swatchBot});
            g.setCornerRadius(dp(10));
            if(i==Themes.clamp(prefs.theme)) g.setStroke(dp(3),0xFFC9A227);
            sq[i].setBackground(g);
        }
    }
    private TextView label(String s){ TextView t=text(s,15,SETTINGS_YELLOW,true);
        inkViews.remove(t); // عنوان حوار الإعدادات لا يتلوّن بالسمة
        t.setGravity(Gravity.START); return t; }
    private TextView text(String s,int sp,String color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(sp);
        t.setTextColor(Color.parseColor(color)); t.setGravity(Gravity.CENTER);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(4),dp(3),dp(4),dp(3));
        if(registeringThemes){
            if("#8A5A2B".equals(color)) accentViews.add(t);
            else if("#7A4A16".equals(color)) mutedViews.add(t);
            else inkViews.add(t);
        }
        return t;
    }
    private TextView led(int sp){
        TextView t=new TextView(this); t.setTextSize(sp);
        ledViews.add(t);
        t.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        t.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(6),dp(4),dp(6),dp(4)); t.setLayoutParams(lp);
        t.setPadding(dp(8),dp(4),dp(8),dp(4));
        return t;
    }
    private View spacer(int h){ View v=new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h))); return v; }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
}
