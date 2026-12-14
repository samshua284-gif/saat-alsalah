package com.saat.alsalah;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private Prefs prefs;
    private TextView clockTv,hijriTv,nextTv,countTv,cityTv;
    private final TextView[] timeTvs=new TextView[6];
    private final LinearLayout[] rows=new LinearLayout[6];
    private Button adhanBtn,sampleBtn;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable ticker=new Runnable(){
        @Override public void run(){ refresh(); handler.postDelayed(this,1000); }
    };
    static final String[][] CITIES={
        {"أدم","22.3833","57.5333"},{"نزوى","22.9333","57.5333"},
        {"مسقط","23.5880","58.3829"},{"صلالة","17.0151","54.0924"},
        {"صحار","24.3461","56.7075"},{"صور","22.5667","59.5289"},
        {"عبري","23.2257","56.5158"},{"الرستاق","23.3900","57.4236"},
        {"إبراء","22.6833","58.5333"},{"خصب","26.1800","56.2500"},
    };

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=new Prefs(this);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ScrollView scroll=new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#1D1208"));
        LinearLayout board=new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(18),dp(22),dp(18),dp(22));
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.parseColor("#FBF3DE"),Color.parseColor("#F3E2BC"),
                      Color.parseColor("#E8CFA0")});
        bg.setCornerRadius(dp(26)); bg.setStroke(dp(3),Color.parseColor("#C9A227"));
        board.setBackground(bg);
        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);
        blp.setMargins(dp(12),dp(12),dp(12),dp(12));
        scroll.addView(board,blp);

        board.addView(text("❁  ﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾  ❁",
            17,"#7A4A16",true));
        board.addView(text("ساعة الصلاة",30,"#8A5A2B",true));
        cityTv=text("",16,"#7A4A16",true); board.addView(cityTv);
        hijriTv=led(24); board.addView(hijriTv);
        clockTv=led(58); board.addView(clockTv);
        nextTv=text("",21,"#5C3A10",true); board.addView(nextTv);
        countTv=text("",18,"#8A5A2B",true); board.addView(countTv);
        board.addView(spacer(10));

        for(int i=0;i<6;i++){
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(6),dp(5),dp(6),dp(5));
            TextView ar=text(PrayerCalc.NAMES_AR[i],22,"#4A2E14",true);
            ar.setGravity(Gravity.CENTER);
            timeTvs[i]=led(30);
            TextView en=text(PrayerCalc.NAMES_EN[i],16,"#7A4A16",false);
            en.setGravity(Gravity.CENTER);
            row.addView(ar,new LinearLayout.LayoutParams(0,-2,1.1f));
            row.addView(timeTvs[i],new LinearLayout.LayoutParams(0,-2,1.3f));
            row.addView(en,new LinearLayout.LayoutParams(0,-2,1.1f));
            rows[i]=row; board.addView(row);
        }
        board.addView(spacer(14));
        LinearLayout btns=new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        Button settings=new Button(this); settings.setText("⚙ الإعدادات والموقع");
        settings.setOnClickListener(v->showSettings());
        adhanBtn=new Button(this);
        adhanBtn.setOnClickListener(v->toggleAdhan());
        btns.addView(settings,new LinearLayout.LayoutParams(0,-2,1));
        btns.addView(adhanBtn,new LinearLayout.LayoutParams(0,-2,1));
        board.addView(btns);
        sampleBtn=new Button(this);
        sampleBtn.setOnClickListener(v->{
            if(AdhanService.playing) AdhanService.stop(this);
            else AdhanService.start(this,"نموذج الأذان");
        });
        board.addView(sampleBtn,new LinearLayout.LayoutParams(-1,-2));
        board.addView(text("المواقيت محسوبة فلكيًا داخل هاتفك دون اتصال. "
            +"أضف الودجت من الشاشة الرئيسية: اضغط مطولًا على فراغ فيها ثم «الأدوات» ثم «ساعة الصلاة».",
            13,"#7A4A16",false));
        setContentView(scroll);
        AlarmReceiver.scheduleTick(this);
        AlarmReceiver.scheduleAdhan(this);
        PrayerWidget.updateAll(this);
    }
    @Override protected void onResume(){ super.onResume(); prefs=new Prefs(this); handler.post(ticker); }
    @Override protected void onPause(){ super.onPause(); handler.removeCallbacks(ticker); }

    private void refresh(){
        Calendar cal=Calendar.getInstance();
        double[] t=prefs.timesFor(cal);
        long now=System.currentTimeMillis();
        long[] next=prefs.nextPrayer(now);
        int idx=(int)next[0];
        cityTv.setText(prefs.city);
        hijriTv.setText(Prefs.hijri(cal));
        clockTv.setText(String.format(Locale.US,"%02d:%02d:%02d",
            cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),cal.get(Calendar.SECOND)));
        Calendar nc=Calendar.getInstance(); nc.setTimeInMillis(next[1]);
        double nh=nc.get(Calendar.HOUR_OF_DAY)+nc.get(Calendar.MINUTE)/60.0;
        nextTv.setText("الصلاة القادمة: "+PrayerCalc.NAMES_AR[idx]+"  "+PrayerCalc.fmt(nh));
        countTv.setText("المتبقي لها: "+Prefs.remaining(next[1]-now));
        for(int i=0;i<6;i++){
            timeTvs[i].setText(PrayerCalc.fmt(t[i]));
            GradientDrawable rowBg=new GradientDrawable();
            rowBg.setCornerRadius(dp(12));
            if(i==idx){ rowBg.setColor(Color.parseColor("#FFE9A8"));
                        rowBg.setStroke(dp(2),Color.parseColor("#C9A227")); }
            else rowBg.setColor(Color.TRANSPARENT);
            rows[i].setBackground(rowBg);
        }
        adhanBtn.setText(prefs.adhan?"🔔 تنبيه الأذان: يعمل":"🔕 تنبيه الأذان: متوقف");
        sampleBtn.setText(AdhanService.playing?"⏹ إيقاف الأذان":"▶ سماع نموذج الأذان");
    }
    private void toggleAdhan(){
        prefs.adhan=!prefs.adhan; prefs.save();
        if(prefs.adhan&&Build.VERSION.SDK_INT>=33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},7);
        AlarmReceiver.scheduleAdhan(this);
        Toast.makeText(this,prefs.adhan
            ?"سيُرفع الأذان بصوته عند دخول وقت كل صلاة"
            :"توقف تنبيه الأذان",Toast.LENGTH_SHORT).show();
        refresh();
    }
    private void showSettings(){
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(8));
        Spinner citySp=new Spinner(this);
        String[] names=new String[CITIES.length+1];
        for(int i=0;i<CITIES.length;i++)names[i]=CITIES[i][0];
        names[CITIES.length]="موقع آخر بالإحداثيات";
        citySp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names));
        int sel=CITIES.length;
        for(int i=0;i<CITIES.length;i++) if(CITIES[i][0].equals(prefs.city)) sel=i;
        citySp.setSelection(sel);
        EditText latEt=new EditText(this); latEt.setHint("خط العرض"); latEt.setText(String.valueOf(prefs.lat));
        EditText lngEt=new EditText(this); lngEt.setHint("خط الطول"); lngEt.setText(String.valueOf(prefs.lng));
        latEt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER
            |android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL|android.text.InputType.TYPE_NUMBER_FLAG_SIGNED);
        lngEt.setInputType(latEt.getInputType());
        Spinner methodSp=new Spinner(this);
        String[] mn=new String[PrayerCalc.METHODS.length];
        for(int i=0;i<mn.length;i++)mn[i]=PrayerCalc.METHODS[i].name;
        methodSp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,mn));
        methodSp.setSelection(prefs.method);
        Spinner asrSp=new Spinner(this);
        asrSp.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,
            new String[]{"العصر: ظل مثل الشيء (الجمهور)","العصر: ظل مثليه (الحنفية)"}));
        asrSp.setSelection(prefs.asrFactor==2?1:0);
        form.addView(label("المدينة")); form.addView(citySp);
        form.addView(label("أو الإحداثيات يدويًا")); form.addView(latEt); form.addView(lngEt);
        form.addView(label("طريقة الحساب")); form.addView(methodSp);
        form.addView(label("مذهب العصر")); form.addView(asrSp);
        new AlertDialog.Builder(this).setTitle("الإعدادات والموقع").setView(form)
            .setPositiveButton("حفظ",(d,w)->{
                try{
                    int ci=citySp.getSelectedItemPosition();
                    if(ci<CITIES.length){
                        prefs.city=CITIES[ci][0];
                        prefs.lat=Double.parseDouble(CITIES[ci][1]);
                        prefs.lng=Double.parseDouble(CITIES[ci][2]);
                    }else{
                        prefs.city="موقعي";
                        prefs.lat=Double.parseDouble(latEt.getText().toString().trim());
                        prefs.lng=Double.parseDouble(lngEt.getText().toString().trim());
                    }
                    prefs.method=methodSp.getSelectedItemPosition();
                    prefs.asrFactor=asrSp.getSelectedItemPosition()==1?2:1;
                    prefs.save();
                    AlarmReceiver.scheduleAdhan(this);
                    PrayerWidget.updateAll(this);
                    refresh();
                }catch(Exception e){
                    Toast.makeText(this,"تحقق من الإحداثيات",Toast.LENGTH_SHORT).show();
                }
            }).setNegativeButton("إلغاء",null).show();
    }
    private TextView label(String s){ TextView t=text(s,15,"#4A2E14",true);
        t.setGravity(Gravity.START); return t; }
    private TextView text(String s,int sp,String color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(sp);
        t.setTextColor(Color.parseColor(color)); t.setGravity(Gravity.CENTER);
        if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(4),dp(3),dp(4),dp(3));
        return t;
    }
    private TextView led(int sp){
        TextView t=new TextView(this); t.setTextSize(sp);
        t.setTextColor(Color.parseColor("#FF2A2A"));
        t.setTypeface(Typeface.MONOSPACE,Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(Color.parseColor("#140B06")); bg.setCornerRadius(dp(10));
        bg.setStroke(dp(1),Color.parseColor("#5C3A10"));
        t.setBackground(bg);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(dp(6),dp(4),dp(6),dp(4)); t.setLayoutParams(lp);
        t.setPadding(dp(8),dp(4),dp(8),dp(4));
        return t;
    }
    private View spacer(int h){ View v=new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h))); return v; }
    private int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density+0.5f); }
}
