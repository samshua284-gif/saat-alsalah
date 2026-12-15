import com.saat.alsalah.AdhanVolume;
import java.nio.file.*;
public class AdhanVolumeTest {
    static int pass=0, fail=0;
    static void eq(String name,int got,int want){
        if(got==want){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        // الحجم نسبة ٠–١٠٠ محفوظة، افتراضيها ٨٠
        eq("default",AdhanVolume.DEFAULT,80);
        eq("clamp low",AdhanVolume.clamp(-5),0);
        eq("clamp high",AdhanVolume.clamp(140),100);
        eq("clamp mid",AdhanVolume.clamp(55),55);
        // ترجمة النسبة إلى درجة قناة المنبّه مهما كان حجم الهاتف الحالي
        eq("0% silent",AdhanVolume.streamIndex(7,0),0);
        eq("100% max",AdhanVolume.streamIndex(7,100),7);
        eq("80% of 7",AdhanVolume.streamIndex(7,80),6);
        eq("50% of 7",AdhanVolume.streamIndex(7,50),4);
        eq("1% at least one step",AdhanVolume.streamIndex(7,1),1);
        eq("over 100 clamped",AdhanVolume.streamIndex(15,140),15);
        eq("no stream max",AdhanVolume.streamIndex(0,80),0);
        // الحفظ في الإعدادات المحفوظة
        String prefs=Files.readString(Path.of(base+"/java/com/saat/alsalah/Prefs.java"));
        is("prefs loads volume",prefs.contains(
            "adhanVolume=AdhanVolume.clamp(sp.getInt(\"adhanVolume\",AdhanVolume.DEFAULT));"),true);
        is("prefs saves volume",prefs.contains(
            ".putInt(\"adhanVolume\",AdhanVolume.clamp(adhanVolume))"),true);
        // منزلق في الإعدادات يحفظ فورًا ويطبّق على الجاري
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("slider exists",main.contains("SeekBar volBar=new SeekBar(this);"),true);
        is("slider label",main.contains("\"حجم صوت الأذان: \"+prefs.adhanVolume+\"٪\""),true);
        is("slider saves immediately",main.contains(
            "prefs.adhanVolume=AdhanVolume.clamp(progress);\n                prefs.save();"),true);
        is("slider applies live",main.contains("AdhanService.applyLiveVolume(MainActivity.this);"),true);
        is("sample same service",main.contains(
            "else AdhanService.start(this,\"نموذج الأذان\");"),true);
        // الخدمة: ضبط قناة المنبّه على المحفوظ وإعادة السابق بعد الانتهاء
        String svc=Files.readString(Path.of(base+"/java/com/saat/alsalah/AdhanService.java"));
        is("service applies saved",svc.contains("applySavedVolume();\n            registerVolumeGuard();"),true);
        is("service sets alarm stream",svc.contains(
            "am.setStreamVolume(AudioManager.STREAM_ALARM,idx,0);"),true);
        is("service reads saved percent",svc.contains("new Prefs(this).adhanVolume"),true);
        is("service restores on destroy",svc.contains(
            "playing=false;\n        unregisterVolumeGuard();\n        restoreAlarmVolume();"),true);
        is("restore previous unconditionally",svc.contains(
            "am.setStreamVolume(AudioManager.STREAM_ALARM,prevAlarmVolume,0);"),true);
        // عيب 1.11 الميداني: MediaPlayer.create يجهّز على قناة الوسائط قبل
        // ضبط USAGE_ALARM فكان تخفيض صوت الهاتف يخفض الأذان
        is("no MediaPlayer.create",svc.contains("player=MediaPlayer.create"),false);
        int attr=svc.indexOf("player.setAudioAttributes");
        int data=svc.indexOf("player.setDataSource");
        int prep=svc.indexOf("player.prepare()");
        int start=svc.indexOf("player.start()");
        is("alarm attributes before data source",attr>=0&&attr<data,true);
        is("data source before prepare",data<prep,true);
        is("prepare before start",prep<start,true);
        is("alarm usage",svc.substring(attr,data).contains("USAGE_ALARM"),true);
        // حارس الحجم أثناء التشغيل وإلغاؤه عند الانتهاء
        is("volume guard observer",svc.contains(
            "Settings.System.CONTENT_URI,true,volumeGuard"),true);
        is("guard reapplies fixed volume",svc.contains(
            "if(am.getStreamVolume(AudioManager.STREAM_ALARM)!=appliedAlarmVolume)"),true);
        is("guard unregistered on destroy",svc.contains(
            "unregisterVolumeGuard();\n        restoreAlarmVolume();"),true);
        is("fallback guard",svc.contains(
            "Settings.System.CONTENT_URI,true,guard"),true);
        // أزرار الصوت في التطبيق أثناء الأذان على قناة المنبّه لا الوسائط
        is("volume keys alarm stream while playing",main.contains(
            "?AudioManager.STREAM_ALARM:AudioManager.USE_DEFAULT_STREAM_TYPE"),true);
        is("fallback notify volume",svc.contains("new Prefs(ctx).adhanVolume"),true);
        System.out.println("AdhanVolumeTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
