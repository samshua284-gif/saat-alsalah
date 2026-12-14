package com.saat.alsalah;
import android.app.*;
import android.content.*;
import android.media.*;
import android.net.Uri;
import android.os.*;

/** تشغيل صوت الأذان الحقيقي (res/raw/adhan.mp3) في خدمة أمامية حتى لا يقتله النظام. */
public class AdhanService extends Service {
    public static final String ACTION_STOP="com.saat.alsalah.ADHAN_STOP";
    public static volatile boolean playing=false;
    private MediaPlayer player;

    public static void start(Context ctx,String title){
        Intent in=new Intent(ctx,AdhanService.class).putExtra("title",title);
        try{
            if(Build.VERSION.SDK_INT>=26) ctx.startForegroundService(in);
            else ctx.startService(in);
        }catch(Exception e){
            // إن منع النظام بدء الخدمة من الخلفية: إشعار بصوت الأذان نفسه
            notifyWithSound(ctx,title);
        }
    }
    public static void stop(Context ctx){
        ctx.startService(new Intent(ctx,AdhanService.class).setAction(ACTION_STOP));
    }
    private static void notifyWithSound(Context ctx,String title){
        NotificationManager nm=(NotificationManager)ctx.getSystemService(NOTIFICATION_SERVICE);
        Uri sound=Uri.parse("android.resource://"+ctx.getPackageName()+"/"+R.raw.adhan);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("adhan_sound","صوت الأذان",
                NotificationManager.IMPORTANCE_HIGH);
            AudioAttributes aa=new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build();
            ch.setSound(sound,aa);
            nm.createNotificationChannel(ch);
        }
        Intent open=new Intent(ctx,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(ctx,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(ctx,"adhan_sound") : new Notification.Builder(ctx);
        b.setSmallIcon(R.drawable.ic_stat).setContentTitle(title)
         .setContentText("﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾")
         .setContentIntent(pi).setAutoCancel(true).setSound(sound);
        nm.notify(200,b.build());
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent!=null&&ACTION_STOP.equals(intent.getAction())){
            stopSelf(); return START_NOT_STICKY;
        }
        String title=intent!=null?intent.getStringExtra("title"):null;
        if(title==null) title="حان وقت الصلاة";
        startForeground(201,buildNotification(title));
        if(player!=null){ player.release(); player=null; }
        player=MediaPlayer.create(this,R.raw.adhan);
        if(player==null){ stopSelf(); return START_NOT_STICKY; }
        player.setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
        player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
        player.setOnCompletionListener(mp->stopSelf());
        player.setOnErrorListener((mp,w,e)->{ stopSelf(); return true; });
        player.start();
        playing=true;
        return START_NOT_STICKY;
    }
    private Notification buildNotification(String title){
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("adhan","تنبيه الأذان",
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("تنبيه عند دخول وقت الصلاة");
            ch.setSound(null,null);
            nm.createNotificationChannel(ch);
        }
        Intent open=new Intent(this,MainActivity.class);
        PendingIntent pi=PendingIntent.getActivity(this,0,open,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Intent stopIn=new Intent(this,AdhanService.class).setAction(ACTION_STOP);
        PendingIntent stopPi=PendingIntent.getService(this,1,stopIn,
            PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b=Build.VERSION.SDK_INT>=26
            ? new Notification.Builder(this,"adhan") : new Notification.Builder(this);
        return b.setSmallIcon(R.drawable.ic_stat).setContentTitle(title)
            .setContentText("﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾")
            .setContentIntent(pi).setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause,"إيقاف الأذان",stopPi)
            .build();
    }
    @Override public void onDestroy(){
        playing=false;
        if(player!=null){ try{player.stop();}catch(Exception ignored){} player.release(); player=null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){ return null; }
}
