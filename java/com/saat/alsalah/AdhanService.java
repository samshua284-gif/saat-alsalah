package com.saat.alsalah;
import android.app.*;
import android.content.*;
import android.media.*;
import android.content.res.AssetFileDescriptor;
import android.database.ContentObserver;
import android.net.Uri;
import android.provider.Settings;
import android.os.*;

/** تشغيل صوت الأذان الحقيقي (res/raw/adhan.mp3) في خدمة أمامية حتى لا يقتله النظام. */
public class AdhanService extends Service {
    public static final String ACTION_STOP="com.saat.alsalah.ADHAN_STOP";
    public static final String ACTION_VOLUME="com.saat.alsalah.ADHAN_VOLUME";
    public static volatile boolean playing=false;
    private MediaPlayer player;
    private int prevAlarmVolume=-1, appliedAlarmVolume=-1;
    // حارس الحجم: أزرار الصوت أثناء التشغيل لا تخفض الأذان عن الحجم المثبّت
    private final ContentObserver volumeGuard=new ContentObserver(
            new Handler(Looper.getMainLooper())){
        @Override public void onChange(boolean selfChange){
            if(player==null||appliedAlarmVolume<0) return;
            try{
                AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
                if(am.getStreamVolume(AudioManager.STREAM_ALARM)!=appliedAlarmVolume)
                    am.setStreamVolume(AudioManager.STREAM_ALARM,appliedAlarmVolume,0);
            }catch(Exception ignored){}
        }
    };
    private boolean guardRegistered=false;
    // 1.52: زر الطاقة نفسه لا يصل التطبيق، لكن ضغطه يطفئ الشاشة،
    // فإطفاء الشاشة أثناء الأذان يوقفه فورًا كما طلب Hilal
    private final BroadcastReceiver screenOffReceiver=new BroadcastReceiver(){
        @Override public void onReceive(Context ctx,Intent intent){
            if(Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) stopSelf();
        }
    };
    private boolean screenOffRegistered=false;
    private void registerScreenOffReceiver(){
        if(screenOffRegistered) return;
        try{
            IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if(Build.VERSION.SDK_INT>=33)
                registerReceiver(screenOffReceiver,f,Context.RECEIVER_NOT_EXPORTED);
            else registerReceiver(screenOffReceiver,f);
            screenOffRegistered=true;
        }catch(Exception ignored){}
    }
    private void unregisterScreenOffReceiver(){
        if(!screenOffRegistered) return;
        try{ unregisterReceiver(screenOffReceiver); }catch(Exception ignored){}
        screenOffRegistered=false;
    }
    private void registerVolumeGuard(){
        if(guardRegistered) return;
        try{
            getContentResolver().registerContentObserver(
                Settings.System.CONTENT_URI,true,volumeGuard);
            guardRegistered=true;
        }catch(Exception ignored){}
    }
    private void unregisterVolumeGuard(){
        if(!guardRegistered) return;
        try{ getContentResolver().unregisterContentObserver(volumeGuard); }
        catch(Exception ignored){}
        guardRegistered=false;
    }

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
    /** تطبيق الحجم المحفوظ فورًا على أذان/نموذج يعمل الآن */
    public static void applyLiveVolume(Context ctx){
        if(!playing) return;
        try{ ctx.startService(new Intent(ctx,AdhanService.class).setAction(ACTION_VOLUME)); }
        catch(Exception ignored){}
    }
    /** ضبط قناة المنبّه على الحجم المحفوظ في التطبيق مهما كان حجم صوت الهاتف،
     *  مع حفظ حجم المنبّه السابق لإعادته بعد انتهاء الأذان */
    private void applySavedVolume(){
        try{
            AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
            if(prevAlarmVolume<0)
                prevAlarmVolume=am.getStreamVolume(AudioManager.STREAM_ALARM);
            int idx=AdhanVolume.streamIndex(
                am.getStreamMaxVolume(AudioManager.STREAM_ALARM),
                new Prefs(this).adhanVolume);
            am.setStreamVolume(AudioManager.STREAM_ALARM,idx,0);
            appliedAlarmVolume=idx;
        }catch(Exception ignored){}
        if(player!=null) player.setVolume(1f,1f);
    }
    private void restoreAlarmVolume(){
        if(prevAlarmVolume<0) return;
        try{
            AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);
            // يعود حجم منبّه الهاتف كما كان قبل الأذان تمامًا، بلا تغيير يبقى بعده
            am.setStreamVolume(AudioManager.STREAM_ALARM,prevAlarmVolume,0);
        }catch(Exception ignored){}
        prevAlarmVolume=-1; appliedAlarmVolume=-1;
    }
    private static void notifyWithSound(Context ctx,String title){
        NotificationManager nm=(NotificationManager)ctx.getSystemService(NOTIFICATION_SERVICE);
        Uri sound=Uri.parse("android.resource://"+ctx.getPackageName()+"/"+R.raw.adhan);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("adhan_sound",
                Lang.adhanSoundChannel(Lang.isEn(new Prefs(ctx).lang)),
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
         .setContentText(Lang.notifText(Lang.isEn(new Prefs(ctx).lang)))
         .setContentIntent(pi).setAutoCancel(true).setSound(sound);
        // الحجم المحفوظ في التطبيق على قناة المنبّه، ويعود السابق بعد مدة المقطع
        try{
            final AudioManager am=(AudioManager)ctx.getSystemService(AUDIO_SERVICE);
            final int prev=am.getStreamVolume(AudioManager.STREAM_ALARM);
            final int idx=AdhanVolume.streamIndex(
                am.getStreamMaxVolume(AudioManager.STREAM_ALARM),
                new Prefs(ctx).adhanVolume);
            am.setStreamVolume(AudioManager.STREAM_ALARM,idx,0);
            // حارس كالخدمة: تخفيض صوت الهاتف أثناء المقطع لا يخفض الأذان
            final ContentObserver guard=new ContentObserver(
                    new Handler(Looper.getMainLooper())){
                @Override public void onChange(boolean selfChange){
                    try{ if(am.getStreamVolume(AudioManager.STREAM_ALARM)!=idx)
                        am.setStreamVolume(AudioManager.STREAM_ALARM,idx,0);
                    }catch(Exception ignored){}
                }
            };
            ctx.getContentResolver().registerContentObserver(
                Settings.System.CONTENT_URI,true,guard);
            // 1.52: إطفاء الشاشة أثناء صوت الإشعار الاحتياطي يلغيه فورًا
            final Context app=ctx.getApplicationContext();
            final boolean[] cleaned={false};
            final BroadcastReceiver[] screenOff=new BroadcastReceiver[1];
            final Runnable cleanup=()->{
                if(cleaned[0]) return; cleaned[0]=true;
                try{ app.unregisterReceiver(screenOff[0]); }catch(Exception ignored){}
                try{ ctx.getContentResolver().unregisterContentObserver(guard); }
                catch(Exception ignored){}
                try{ am.setStreamVolume(AudioManager.STREAM_ALARM,prev,0); }
                catch(Exception ignored){}
            };
            screenOff[0]=new BroadcastReceiver(){
                @Override public void onReceive(Context c,Intent intent){
                    if(Intent.ACTION_SCREEN_OFF.equals(intent.getAction())){
                        nm.cancel(200); cleanup.run();
                    }
                }
            };
            IntentFilter f=new IntentFilter(Intent.ACTION_SCREEN_OFF);
            if(Build.VERSION.SDK_INT>=33)
                app.registerReceiver(screenOff[0],f,Context.RECEIVER_NOT_EXPORTED);
            else app.registerReceiver(screenOff[0],f);
            new Handler(Looper.getMainLooper()).postDelayed(cleanup,35000);
        }catch(Exception ignored){}
        nm.notify(200,b.build());
    }

    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent!=null&&ACTION_STOP.equals(intent.getAction())){
            stopSelf(); return START_NOT_STICKY;
        }
        if(intent!=null&&ACTION_VOLUME.equals(intent.getAction())){
            if(player!=null) applySavedVolume();
            else stopSelf();
            return START_NOT_STICKY;
        }
        String title=intent!=null?intent.getStringExtra("title"):null;
        if(title==null) title=Lang.defaultTitle(Lang.isEn(new Prefs(this).lang));
        startForeground(201,buildNotification(title));
        if(player!=null){ player.release(); player=null; }
        // السبب الجذري لعيب 1.11: MediaPlayer.create يُجهّز المشغّل فورًا
        // على قناة الوسائط الافتراضية، فلا أثر لضبط USAGE_ALARM بعده،
        // وكان تخفيض صوت الهاتف (الوسائط) يخفض الأذان. هنا تُضبط خصائص
        // الصوت على قناة المنبّه قبل مصدر البيانات والتجهيز.
        try{
            player=new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
            AssetFileDescriptor afd=getResources().openRawResourceFd(R.raw.adhan);
            player.setDataSource(afd.getFileDescriptor(),
                afd.getStartOffset(),afd.getLength());
            afd.close();
            applySavedVolume();
            registerVolumeGuard();
            registerScreenOffReceiver();
            player.setWakeMode(this,PowerManager.PARTIAL_WAKE_LOCK);
            player.setOnCompletionListener(mp->stopSelf());
            player.setOnErrorListener((mp,w,e)->{ stopSelf(); return true; });
            player.prepare();
            player.start();
        }catch(Exception e){
            stopSelf(); return START_NOT_STICKY;
        }
        playing=true;
        return START_NOT_STICKY;
    }
    private Notification buildNotification(String title){
        NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=26){
            NotificationChannel ch=new NotificationChannel("adhan",
                Lang.adhanChannel(Lang.isEn(new Prefs(this).lang)),
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription(Lang.adhanChannelDesc(Lang.isEn(new Prefs(this).lang)));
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
            .setContentText(Lang.notifText(Lang.isEn(new Prefs(this).lang)))
            .setContentIntent(pi).setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause,
                Lang.stopAdhan(Lang.isEn(new Prefs(this).lang)),stopPi)
            .build();
    }
    @Override public void onDestroy(){
        unregisterScreenOffReceiver();
        playing=false;
        unregisterVolumeGuard();
        restoreAlarmVolume();
        if(player!=null){ try{player.stop();}catch(Exception ignored){} player.release(); player=null; }
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){ return null; }
}
