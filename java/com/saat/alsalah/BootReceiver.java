package com.saat.alsalah;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx,Intent intent){
        AppLocale.sync(ctx,new Prefs(ctx).lang);
        PrayerWidget.updateAll(ctx);
        AlarmReceiver.scheduleTick(ctx);
        AlarmReceiver.scheduleAdhan(ctx);
        LocationReceiver.register(ctx);
    }
}
