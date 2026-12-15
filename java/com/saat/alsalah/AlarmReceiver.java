package com.saat.alsalah;
import android.app.*;
import android.content.*;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String ACTION_TICK="com.saat.alsalah.TICK";
    public static final String ACTION_ADHAN="com.saat.alsalah.ADHAN";
    @Override public void onReceive(Context ctx,Intent intent){
        String a=intent.getAction();
        if(ACTION_ADHAN.equals(a)){
            Prefs p=new Prefs(ctx);
            if(p.adhan){
                int idx=intent.getIntExtra("idx",0);
                AdhanService.start(ctx,Lang.prayerTimeTitle(idx,Lang.isEn(p.lang)));
            }
            scheduleAdhan(ctx);
        }
        PrayerWidget.updateAll(ctx);
        scheduleTick(ctx);
    }
    public static void scheduleTick(Context ctx){
        AlarmManager am=(AlarmManager)ctx.getSystemService(Context.ALARM_SERVICE);
        // 1.33: النبضة منبّه دقيق يوقظ الهاتف لحظة قصيرة كل
        // دقيقة. كان إذن المنبّه الدقيق غير ممنوح افتراضيًا
        // (SCHEDULE_EXACT_ALARM على أندرويد 13+) فسقطت النبضة
        // إلى منبّه غير دقيق يؤجّله النظام ويجمّعه، فوقف
        // عدّاد الودجت عند ١٢:٥٩ والهاتف ١:٠١ ولم يتحرك إلا
        // بفتح التطبيق، وتأخر أذان الظهر دقيقتين للسبب نفسه.
        // الآن USE_EXACT_ALARM في المانيفست — إذن تلقائي
        // لتطبيقات الساعة والمنبّه، وهذا تطبيق ساعة صلاة
        // وأذان — فيُمنح المنبّه الدقيق بلا طلب من المستخدم،
        // وتعمل النبضة والأذان في وقتهما والتطبيق مغلق.
        long next=TickSchedule.nextTickAt(System.currentTimeMillis());
        PendingIntent pi=PendingIntent.getBroadcast(ctx,9001,
            new Intent(ctx,AlarmReceiver.class).setAction(ACTION_TICK),
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        setAlarm(am,next,pi);
    }
    public static void scheduleAdhan(Context ctx){
        Prefs p=new Prefs(ctx);
        AlarmManager am=(AlarmManager)ctx.getSystemService(Context.ALARM_SERVICE);
        long now=System.currentTimeMillis();
        // جدولة الصلوات القادمة اليوم وغدًا (عدا الشروق)
        int code=9100;
        for(int d=0;d<2;d++){
            java.util.Calendar cal=java.util.Calendar.getInstance();
            cal.add(java.util.Calendar.DAY_OF_YEAR,d);
            double[] t=p.timesFor(cal);
            for(int i=0;i<6;i++){
                if(i==1) continue;
                long at=Prefs.atTime(cal,t[i]);
                Intent in=new Intent(ctx,AlarmReceiver.class).setAction(ACTION_ADHAN)
                    .putExtra("idx",i);
                PendingIntent pi=PendingIntent.getBroadcast(ctx,code++,in,
                    PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                if(p.adhan&&at>now) setAlarm(am,at,pi); else am.cancel(pi);
            }
        }
    }
    static void setAlarm(AlarmManager am,long at,PendingIntent pi){
        try{
            if(Build.VERSION.SDK_INT>=31&&!am.canScheduleExactAlarms())
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
            else
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        }catch(SecurityException e){
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        }
    }
}
