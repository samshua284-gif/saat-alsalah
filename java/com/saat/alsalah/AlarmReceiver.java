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
                notifyAdhan(ctx,PrayerCalc.NAMES_AR[idx]);
            }
            scheduleAdhan(ctx);
        }
        PrayerWidget.updateAll(ctx);
        scheduleTick(ctx);
    }
    private void notifyAdhan(Context ctx,String name){
        NotificationManager nm=(NotificationManager)ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("adhan","تنبيه الأذان",
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيه عند دخول وقت الصلاة");
            nm.createNotificationChannel(ch);
        }
        Intent open=new Intent(ctx,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(ctx,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(ctx,"adhan") : new Notification.Builder(ctx);
        b.setSmallIcon(R.drawable.ic_stat).setContentTitle("حان وقت صلاة "+name)
         .setContentText("﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾")
         .setContentIntent(pi).setAutoCancel(true)
         .setDefaults(Notification.DEFAULT_SOUND|Notification.DEFAULT_VIBRATE);
        nm.notify(100+(int)(System.currentTimeMillis()%1000),b.build());
    }
    public static void scheduleTick(Context ctx){
        AlarmManager am=(AlarmManager)ctx.getSystemService(Context.ALARM_SERVICE);
        long next=(System.currentTimeMillis()/60000+1)*60000+500;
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
