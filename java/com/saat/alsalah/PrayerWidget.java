package com.saat.alsalah;
import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import java.util.Calendar;

public class PrayerWidget extends AppWidgetProvider {
    // 1.69: بلاغ Hilal «اهتزاز او انعكاس في الودجت» عند تغيير
    // اللغة — تحديثات متتالية بمحتوى واحد (تبديل اللغة، ثم
    // مغادرة الواجهة، ثم نبضة الدقيقة، ثم اسم المكان) كانت
    // تعيد رسم الودجت أمام عينيه فيومض. بصمة المحتوى المرسل
    // أخيرًا لكل ودجت: updateAll لا يرسل محتوى مطابقًا لما
    // أُرسل، فالتبديل رسم واحد بلغة التطبيق ولا وميض بعده.
    // تحديث النظام نفسه (onUpdate/تغيير الحجم) يُرسل دائمًا
    // لأن المضيف قد يكون فقد العرض، ويُسجّل بصمته.
    private static final java.util.Map<Integer,String> lastSent=
        new java.util.HashMap<>();
    private static volatile String lastBuiltSignature="";
    private static void send(AppWidgetManager mgr,int id,RemoteViews rv){
        send(mgr,id,rv,false);
    }
    // 1.70: الاهتزاز باقٍ بعد 1.69 — التحديث الكامل يعيد نفخ
    // تخطيط الودجت فيومض/ينعكس عند سامسونج. تحديث المحتوى
    // (لغة/دقيقة) جزئي على العرض القائم بلا إعادة نفخ، والكامل
    // وحده لطلب النظام (onUpdate/تغيير الحجم) أو أول إرسال في
    // العملية إن فقد المضيف عرضه.
    private static void send(AppWidgetManager mgr,int id,RemoteViews rv,
            boolean partial){
        boolean known;
        synchronized(lastSent){ known=lastSent.containsKey(id); }
        if(partial&&known) mgr.partiallyUpdateAppWidget(id,rv);
        else mgr.updateAppWidget(id,rv);
        synchronized(lastSent){ lastSent.put(id,lastBuiltSignature); }
    }
    @Override public void onUpdate(Context ctx,AppWidgetManager mgr,int[] ids){
        for(int id:ids) send(mgr,id,buildViews(ctx,mgr.getAppWidgetOptions(id)));
        AlarmReceiver.scheduleTick(ctx);
    }
    @Override public void onAppWidgetOptionsChanged(Context ctx,AppWidgetManager mgr,
            int id,android.os.Bundle options){
        send(mgr,id,buildViews(ctx,options));
        // 1.33: تغيير حجم الودجت يعيد تأكيد سلسلة النبضة الدقيقة
        AlarmReceiver.scheduleTick(ctx);
    }
    @Override public void onEnabled(Context ctx){
        AlarmReceiver.scheduleTick(ctx); AlarmReceiver.scheduleAdhan(ctx);
    }
    public static synchronized void updateAll(Context ctx){
        AppLocale.sync(ctx,new Prefs(ctx).lang);
        AppWidgetManager mgr=AppWidgetManager.getInstance(ctx);
        for(Class<?> provider:new Class<?>[]{PrayerWidget.class,PrayerWidgetEn.class}){
            int[] ids=mgr.getAppWidgetIds(new ComponentName(ctx,provider));
            for(int id:ids){
                RemoteViews rv=buildViews(ctx,mgr.getAppWidgetOptions(id));
                // 1.69: محتوى مطابق لآخر مرسل لا يُعاد إرساله
                synchronized(lastSent){
                    if(lastBuiltSignature.equals(lastSent.get(id))) continue;
                }
                send(mgr,id,rv,true);
            }
        }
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
        // 1.48: فراغا الودجت العربي متوازنان بصريًا،
        // وآخر سطر كامل الحروف (WidgetSize)
        int[] rootPad=WidgetSize.rootPaddingDp(size,en);
        float density=ctx.getResources().getDisplayMetrics().density;
        rv.setViewPadding(R.id.wRoot,
            Math.round(rootPad[0]*density),Math.round(rootPad[1]*density),
            Math.round(rootPad[2]*density),Math.round(rootPad[3]*density));
        rv.setInt(R.id.wRoot,"setBackgroundResource",bgFor(p.theme));
        // لون الساعة يتناوب كل ١٥ دقيقة: لون الصورة الأوسط ← أصفر كريمي
        // ← أزرق فاتح، وعلامة العدّاد وحدها أبيض شفاف (1.53)
        int minuteOfDay=cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE);
        int clockColor=Themes.clockColorAtMinuteOfDay(minuteOfDay);
        // العدّاد نص يُكتب كل دقيقة بأرقام لغة العرض، لا TextClock
        // يأخذ أرقام لغة الهاتف فيبقى عربيًا في وضع English (1.14)
        rv.setTextViewText(R.id.wClock,Lang.clockText(
            cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),en));
        rv.setTextColor(R.id.wClock,clockColor);
        // 1.15: عدّاد الودجت في الإنجليزية أصغر قليلًا، وحرفه معه
        // 1.25: وكل الأسطر في كل الأحجام تُصغَّر بنسبة تلائم حجم
        // الودجت الفعلي حتى تظهر كل المعلومات بلا قص ولا إخفاء،
        // 1.29: وتُكبَّر معًا عند طوله حتى يمتلئ بلا فراغ سفلي.
        // 1.32: أحجام الخطوط بالـsp فتكبر مع حجم خط نظام الهاتف
        // (fontScale) ولو بقي الودجت بالـdp كما هو، فالملاءمة
        // تُحسب على الحجم الفعّال (الأبعاد مقسومة على fontScale)
        // حتى لا يفيض المحتوى ويُقصّ آخر سطر عند أي حجم
        float fontScale=ctx.getResources().getConfiguration().fontScale;
        if(!(fontScale>0)) fontScale=1f;
        fontScale=Math.max(0.75f,Math.min(1.75f,fontScale));
        double fit=WidgetSize.fitScale(size,en,
            Math.round(w/fontScale),Math.round(h/fontScale));
        rv.setTextViewTextSize(R.id.wClock,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.clockSp(size,en),fit,en));
        rv.setTextViewTextSize(R.id.wAmPm,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.amPmSp(size,en),fit,en));
        rv.setTextViewTextSize(R.id.wHijri,
            TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.HIJRI),fit,en));
        // 1.43: فراغ سطر بعد عدّاد التوقيت الإنجليزي وحده
        // كالظاهر في العربي، وبقية الأسطر كما هي: حشو علوي
        // قبل سطر الهجري بالإنجليزية فقط، ومحسوب في ملاءمة
        // WidgetSize فلا يُقصّ أي سطر في كل الأحجام
        int clockGapPx=en?(int)Math.round(WidgetSize.EN_CLOCK_GAP
            *WidgetSize.scaledSp(WidgetSize.clockSp(size,true),fit,true)
            *fontScale*ctx.getResources().getDisplayMetrics().density):0;
        rv.setViewPadding(R.id.wHijri,0,clockGapPx,0,0);
        rv.setTextViewTextSize(R.id.wNext,TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.scaledSp(WidgetSize.lineSp(size,WidgetSize.NEXT),fit,en));
        int countdownSp=WidgetSize.scaledSp(
            WidgetSize.lineSp(size,WidgetSize.COUNTDOWN),fit,en);
        rv.setTextViewTextSize(R.id.wCountdown,TypedValue.COMPLEX_UNIT_SP,
            countdownSp);
        // 1.44: «المتبقي» أكثر شفافية في مستطيل شفاف بحواف
        // صغيرة جدًا (3dp)؛ حشوه صغير متناسب مع خطه ومحسوب
        // في WidgetSize فلا يزاحم الأسطر المجاورة ولا يقصّها
        float countdownPx=countdownSp*fontScale
            *ctx.getResources().getDisplayMetrics().density;
        int rectHPad=(int)Math.round(
            WidgetSize.COUNTDOWN_RECT_HPAD*countdownPx);
        int rectVPad=(int)Math.round(
            WidgetSize.COUNTDOWN_RECT_VPAD*countdownPx);
        rv.setViewPadding(R.id.wCountdown,rectHPad,rectVPad,rectHPad,rectVPad);
        rv.setViewVisibility(R.id.wCountdown,
            WidgetSize.showCountdown(size,w,h)?View.VISIBLE:View.GONE);
        // 1.27: آخر سطر أكبر قليلًا باللغتين بطلب Hilal
        rv.setTextViewTextSize(R.id.wTimes,
            TypedValue.COMPLEX_UNIT_SP,
            WidgetSize.timesSp(size,en,fit));
        rv.setTextViewText(R.id.wAmPm,Lang.amPm(cal.get(Calendar.HOUR_OF_DAY),en));
        // 1.22: AM/PM ظاهرة يمين عدّاد الودجت بالإنجليزية
        // و«ص»/«م» يساره بالعربية؛ 1.53: العلامة وحدها أبيض
        // شفاف باللغتين وبحجمها الحالي، ولون العدّاد كما هو
        rv.setViewVisibility(R.id.wAmPm,View.VISIBLE);
        rv.setTextColor(R.id.wAmPm,Themes.CLOCK_MARKER_WHITE_TRANSPARENT);
        rv.setTextColor(R.id.wHijri,th.wHijri);
        rv.setTextColor(R.id.wNext,th.wNext);
        rv.setTextColor(R.id.wCountdown,th.wCountdown);
        rv.setTextColor(R.id.wTimes,th.wTimes);
        rv.setTextViewText(R.id.wHijri,Prefs.hijri(cal,en)+" · "+p.displayCity(en));
        rv.setTextViewText(R.id.wNext,Lang.widgetNext(
            Lang.prayerName(idx,en),Lang.fmtTime(hourOf(next[1]),en),en));
        rv.setTextViewText(R.id.wCountdown,
            Lang.widgetRemaining(Prefs.remaining(next[1]-now,en),en));
        // 1.28: كل صلاة وتوقيتها وحرفها وحدة لا تنفصل عند
        // الالتفاف، فلا ينزل حرف «م» بجانب العصر سطرًا وحده
        rv.setTextViewText(R.id.wTimes,Lang.timesLine(t,en));
        Intent open=new Intent(ctx,MainActivity.class);
        rv.setOnClickPendingIntent(R.id.wRoot,PendingIntent.getActivity(ctx,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        // 1.69: بصمة كل ما يظهر في الودجت، لمقارنتها بآخر مرسل
        lastBuiltSignature=layout+"|"+size+"|"+en+"|"+p.theme+"|"+w+"x"+h
            +"|"+fontScale+"|"+clockColor+"|"
            +Lang.clockText(cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),en)+"|"
            +Lang.amPm(cal.get(Calendar.HOUR_OF_DAY),en)+"|"
            +Prefs.hijri(cal,en)+" · "+p.displayCity(en)+"|"
            +Lang.widgetNext(Lang.prayerName(idx,en),
                Lang.fmtTime(hourOf(next[1]),en),en)+"|"
            +((next[1]-now)/60000)+"|" // المتبقي بدقة الدقيقة: ثوانيه وحدها لا تعيد الرسم
            +Lang.timesLine(t,en);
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
