package com.saat.alsalah;
import android.app.PendingIntent;
import android.content.*;
import android.location.*;
import android.os.Build;
import java.util.ArrayList;

/** تحديث تلقائي عند الانتقال: مراقبة اقتصادية عبر PendingIntent يوقظها النظام،
 *  بلا خدمة أمامية وبلا تتبع مستمر — لقطة كل ربع ساعة على الأقل وبعد ٣ كم حركة،
 *  ولا تُحدَّث المواقيت إلا إذا ابتعد ٥ كم فأكثر عن الموقع المحفوظ. */
public class LocationReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx,Intent intent){
        Prefs prefs=new Prefs(ctx);
        if(!prefs.autoLoc) return;
        Location loc=null;
        try{
            ArrayList<Location> list=intent.getParcelableArrayListExtra(
                LocationManager.KEY_LOCATIONS);
            if(list!=null&&!list.isEmpty()) loc=list.get(list.size()-1);
            if(loc==null) loc=intent.getParcelableExtra(LocationManager.KEY_LOCATION_CHANGED);
        }catch(Exception e){}
        if(loc==null) return;
        if(!GpsFix.movedEnough(prefs.lat,prefs.lng,loc.getLatitude(),loc.getLongitude()))
            return;
        prefs.city=CityName.nearest(loc.getLatitude(),loc.getLongitude());
        prefs.lat=loc.getLatitude(); prefs.lng=loc.getLongitude();
        prefs.save();
        AlarmReceiver.scheduleAdhan(ctx);
        PrayerWidget.updateAll(ctx);
    }
    private static PendingIntent pending(Context ctx){
        Intent i=new Intent(ctx,LocationReceiver.class);
        int flags=PendingIntent.FLAG_UPDATE_CURRENT;
        if(Build.VERSION.SDK_INT>=31) flags|=PendingIntent.FLAG_MUTABLE;
        return PendingIntent.getBroadcast(ctx,41,i,flags);
    }
    /** تسجيل المراقبة إن كان الخيار يعمل والإذن موجودًا؛ يُستدعى عند الفتح والإقلاع والتفعيل */
    public static void register(Context ctx){
        Prefs prefs=new Prefs(ctx);
        if(!prefs.autoLoc) return;
        if(ctx.checkSelfPermission("android.permission.ACCESS_FINE_LOCATION")
                !=android.content.pm.PackageManager.PERMISSION_GRANTED
            &&ctx.checkSelfPermission("android.permission.ACCESS_COARSE_LOCATION")
                !=android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        LocationManager lm=(LocationManager)ctx.getSystemService(Context.LOCATION_SERVICE);
        if(lm==null) return;
        PendingIntent pi=pending(ctx);
        // مزوّدات اقتصادية أولًا: الشبكة والسلبية؛ وGPS إن لم يوجد غيره
        boolean any=false;
        String[] cheap={LocationManager.NETWORK_PROVIDER,LocationManager.PASSIVE_PROVIDER};
        for(String p:cheap){
            try{
                if(lm.isProviderEnabled(p)){
                    lm.requestLocationUpdates(p,GpsFix.AUTO_MIN_TIME_MS,
                        GpsFix.AUTO_MIN_DIST_M,pi);
                    any=true;
                }
            }catch(Exception e){}
        }
        if(!any){
            try{
                if(lm.isProviderEnabled(LocationManager.GPS_PROVIDER))
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER,
                        GpsFix.AUTO_MIN_TIME_MS,GpsFix.AUTO_MIN_DIST_M,pi);
            }catch(Exception e){}
        }
    }
    public static void unregister(Context ctx){
        try{
            LocationManager lm=(LocationManager)ctx.getSystemService(Context.LOCATION_SERVICE);
            if(lm!=null) lm.removeUpdates(pending(ctx));
        }catch(Exception e){}
    }
}
