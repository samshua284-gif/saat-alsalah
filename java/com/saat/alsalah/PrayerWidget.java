package com.saat.alsalah;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class PrayerWidget extends AppWidgetProvider {
    @Override public void onUpdate(Context ctx,AppWidgetManager mgr,int[] ids){
        for(int id:ids) mgr.updateAppWidget(id,buildViews(ctx,mgr.getAppWidgetOptions(id)));
        AlarmReceiver.scheduleTick(ctx);
    }
    @Override public void onAppWidgetOptionsChanged(Context ctx,AppWidgetManager mgr,
            int id,android.os.Bundle options){
        mgr.updateAppWidget(id,buildViews(ctx,options));
    }
    @Override public void onEnabled(Context ctx){
        AlarmReceiver.scheduleTick(ctx); AlarmReceiver.scheduleAdhan(ctx);
    }
    public static void updateAll(Context ctx){
        AppWidgetManager mgr=AppWidgetManager.getInstance(ctx);
        int[] ids=mgr.getAppWidgetIds(new ComponentName(ctx,PrayerWidget.class));
        for(int id:ids) mgr.updateAppWidget(id,buildViews(ctx,mgr.getAppWidgetOptions(id)));
    }
    static RemoteViews buildViews(Context ctx,android.os.Bundle options){
        Prefs p=new Prefs(ctx);
        long now=System.currentTimeMillis();
        Calendar cal=Calendar.getInstance();
        double[] t=p.timesFor(cal);
        long[] next=p.nextPrayer(now);
        int idx=(int)next[0];
        int w=options!=null?options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250):250;
        int h=options!=null?options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,150):150;
        int size=WidgetSize.layoutFor(w,h);
        int layout=size==WidgetSize.SMALL?R.layout.widget_small
            :size==WidgetSize.MEDIUM?R.layout.widget_medium:R.layout.widget;
        RemoteViews rv=new RemoteViews(ctx.getPackageName(),layout);
        // السمة المختارة تنعكس في الودجت: خلفيته وألوان نصوصه
        Themes th=Themes.of(p.theme);
        boolean en=Lang.isEn(p.lang);
        // اتجاه الودجت وصفّ عدّاده بلغة العرض: إنجليزيًا LTR
        // فتقع AM/PM يمين العدّاد (1.22 بطلب Hilal)، وعربيًا RTL
        // فتقع «ص»/«م» يسار العدّاد كما هي
        rv.setInt(R.id.wRoot,"setLayoutDirection",en?0:1);
        rv.setInt(R.id.wClockRow,"setLayoutDirection",en?0:1);
        rv.setInt(R.id.wRoot,"setBackgroundResource",bgFor(p.theme));
        // لون الساعة يتناوب كل ١٥ دقيقة: نحاسي ← أصفر كريمي ← أزرق فاتح،
        // وحرف الصباح/المساء جانب التوقيت بلون الساعة نفسه
        int minuteOfDay=cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE);
        int clockColor=Themes.clockColorAtMinuteOfDay(minuteOfDay);
        // العدّاد نص يُكتب كل دقيقة بأرقام لغة العرض، لا TextClock
        // يأخذ أرقام لغة الهاتف فيبقى عربيًا في وضع English (1.14)
        rv.setTextViewText(R.id.wClock,Lang.clockText(
            cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),en));
        rv.setTextColor(R.id.wClock,clockColor);
        // 1.15: عدّاد الودجت في الإنجليزية أصغر قليلًا، وحرفه معه
        // 1.24: وكل الأسطر تُصغَّر بنسبة تلائم حجم الودجت الفعلي
        // حتى لا تُقصّ معلومات الصلاة عند تصغيره
        double fit=WidgetSize.fitScale(size,en,w,h);
        rv.setTextViewTextSize(R.id.wClock,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.clockSp(size,en),fit));
        rv.setTextViewTextSize(R.id.wAmPm,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.amPmSp(size,en),fit));
        if(size!=WidgetSize.SMALL) rv.setTextViewTextSize(R.id.wHijri,
            TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.HIJRI),fit));
        rv.setTextViewTextSize(R.id.wNext,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.NEXT),fit));
        rv.setTextViewTextSize(R.id.wCountdown,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.COUNTDOWN),fit));
        rv.setViewVisibility(R.id.wCountdown,
            WidgetSize.showCountdown(size,w,h)?View.VISIBLE:View.GONE);
        if(size==WidgetSize.LARGE) rv.setTextViewTextSize(R.id.wTimes,
            TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.TIMES),fit));
        rv.setTextViewText(R.id.wAmPm,Lang.amPm(cal.get(Calendar.HOUR_OF_DAY),en));
        // 1.22: AM/PM ظاهرة يمين عدّاد الودجت بالإنجليزية
        // و«ص»/«م» يساره بالعربية
        rv.setViewVisibility(R.id.wAmPm,View.VISIBLE);
        rv.setTextColor(R.id.wAmPm,clockColor);
        rv.setTextColor(R.id.wHijri,th.wHijri);
        rv.setTextColor(R.id.wNext,th.wNext);
        rv.setTextColor(R.id.wCountdown,th.wCountdown);
        rv.setTextColor(R.id.wTimes,th.wTimes);
        rv.setTextViewText(R.id.wHijri,Prefs.hijri(cal,en)+" · "+Lang.city(p.city,en));
        rv.setTextViewText(R.id.wNext,Lang.widgetNext(
            Lang.prayerName(idx,en),Lang.fmtTime(hourOf(next[1]),en),en));
        rv.setTextViewText(R.id.wCountdown,
            Lang.widgetRemaining(Prefs.remaining(next[1]-now,en),en));
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<6;i++){
            if(i>0)sb.append("   ");
            sb.append(Lang.prayerName(i,en)).append(" ").append(Lang.fmtTime(t[i],en));
        }
        rv.setTextViewText(R.id.wTimes,sb.toString());
        Intent open=new Intent(ctx,MainActivity.class);
        rv.setOnClickPendingIntent(R.id.wRoot,PendingIntent.getActivity(ctx,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }
    static int bgFor(int theme){
        switch(Themes.clamp(theme)){
            case Themes.HERITAGE: return R.drawable.widget_bg_heritage;
            case Themes.NIGHT: return R.drawable.widget_bg_night;
            case Themes.MODERN: return R.drawable.widget_bg_modern;
            default: return R.drawable.widget_bg;
        }
    }
    private static double hourOf(long ms){
        Calendar c=Calendar.getInstance(); c.setTimeInMillis(ms);
        return c.get(Calendar.HOUR_OF_DAY)+c.get(Calendar.MINUTE)/60.0;
    }
}
