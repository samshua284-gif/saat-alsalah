import com.saat.alsalah.TickSchedule;
import java.nio.file.*;
public class WidgetTickTest {
    static int pass=0, fail=0;
    static void eq(String name,long got,long want){
        if(got==want){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        // النبضة بعد نصف ثانية من بداية الدقيقة التالية دائمًا:
        // لا قبل تغيّر الدقيقة فيعرض العدّاد دقيقة ماضية،
        // ولا تتأخر عنها أكثر من نصف ثانية
        eq("at minute start",TickSchedule.nextTickAt(0),60500);
        eq("mid minute",TickSchedule.nextTickAt(30000),60500);
        eq("last ms of minute",TickSchedule.nextTickAt(59999),60500);
        eq("just after tick",TickSchedule.nextTickAt(60500),120500);
        // لقطة Hilal: الودجت ١٢:٥٩ والهاتف ١:٠١ — نبضة ١:٠٠
        // ونبضة ١:٠١ مجدولتان على رأس دقيقتيهما
        long m1259=12L*3600000+59L*60000;
        eq("12:59 tick to 13:00",TickSchedule.nextTickAt(m1259+30000),
            13L*3600000+500);
        eq("13:00 tick to 13:01",TickSchedule.nextTickAt(13L*3600000+500),
            13L*3600000+60500);
        // مسح يوم كامل: كل نبضة داخل (0.5 ، 60.5] ثانية قادمة
        boolean bounded=true;
        for(long now=0;now<86400000L;now+=9973){
            long d=TickSchedule.nextTickAt(now)-now;
            if(d<=500||d>60500) bounded=false;
        }
        is("tick always within a minute",bounded,true);
        // إذن المنبّه الدقيق التلقائي في المانيفست، وإعادة
        // الجدولة بعد إعادة التشغيل وبعد تحديث التطبيق
        String manifest=Files.readString(Path.of(base+"/AndroidManifest.xml"));
        is("use exact alarm permission",manifest.contains(
            "android.permission.USE_EXACT_ALARM"),true);
        is("schedule exact kept for older",manifest.contains(
            "android.permission.SCHEDULE_EXACT_ALARM"),true);
        is("boot completed",manifest.contains(
            "android.intent.action.BOOT_COMPLETED"),true);
        is("package replaced",manifest.contains(
            "android.intent.action.MY_PACKAGE_REPLACED"),true);
        is("time set",manifest.contains(
            "android.intent.action.TIME_SET"),true);
        // النبضة منبّه دقيق موقظ، وتعيد جدولة نفسها كل مرة،
        // وتُجدول من الودجت وإقلاع الهاتف وفتح التطبيق
        String alarm=Files.readString(Path.of(
            base+"/java/com/saat/alsalah/AlarmReceiver.java"));
        is("tick uses TickSchedule",alarm.contains(
            "TickSchedule.nextTickAt(System.currentTimeMillis())"),true);
        is("exact alarm",alarm.contains(
            "am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi)"),true);
        is("tick reschedules itself",alarm.contains(
            "PrayerWidget.updateAll(ctx);\n        scheduleTick(ctx);"),true);
        String boot=Files.readString(Path.of(
            base+"/java/com/saat/alsalah/BootReceiver.java"));
        is("boot schedules tick",boot.contains(
            "AlarmReceiver.scheduleTick(ctx);"),true);
        is("boot schedules adhan",boot.contains(
            "AlarmReceiver.scheduleAdhan(ctx);"),true);
        String widget=Files.readString(Path.of(
            base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget update schedules tick",widget.contains(
            "AlarmReceiver.scheduleTick(ctx);"),true);
        is("widget resize schedules tick",widget.split(
            "AlarmReceiver\\.scheduleTick\\(ctx\\);").length-1>=3,true);
        System.out.println("WidgetTickTest "+pass+"/"+(pass+fail));
        if(fail>0) System.exit(1);
    }
}
