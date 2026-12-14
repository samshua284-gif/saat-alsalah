import com.saat.alsalah.Themes;
import java.nio.file.*;
public class WidgetClockColorTest {
    static int pass=0, fail=0;
    static void eq(String name,int got,int want){
        if(got==want){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+Integer.toHexString(got)
                +" want="+Integer.toHexString(want));}
    }
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        int R=Themes.CLOCK_RED, Y=Themes.CLOCK_YELLOW, G=Themes.CLOCK_LIGHT_GREEN;
        // التناوب كل ربع ساعة: أحمر ← أصفر ← أخضر فاتح ← أحمر
        eq("00:00 red",Themes.clockColorAtMinuteOfDay(0),R);
        eq("00:14 red",Themes.clockColorAtMinuteOfDay(14),R);
        eq("00:15 yellow",Themes.clockColorAtMinuteOfDay(15),Y);
        eq("00:29 yellow",Themes.clockColorAtMinuteOfDay(29),Y);
        eq("00:30 light green",Themes.clockColorAtMinuteOfDay(30),G);
        eq("00:44 light green",Themes.clockColorAtMinuteOfDay(44),G);
        eq("00:45 red again",Themes.clockColorAtMinuteOfDay(45),R);
        eq("01:00 yellow",Themes.clockColorAtMinuteOfDay(60),Y);
        eq("01:15 light green",Themes.clockColorAtMinuteOfDay(75),G);
        eq("01:30 red",Themes.clockColorAtMinuteOfDay(90),R);
        // آخر اليوم ثم منتصف الليل يستمر التناوب بلا قفزة
        eq("23:45 light green",Themes.clockColorAtMinuteOfDay(23*60+45),G);
        eq("23:59 light green",Themes.clockColorAtMinuteOfDay(1439),G);
        eq("wrap 1440 red",Themes.clockColorAtMinuteOfDay(1440),R);
        // الألوان الثلاثة متميزة فعلًا
        is("colors distinct",R!=Y&&Y!=G&&R!=G,true);
        // الودجت يستعمل التناوب، واللوحة بلا دبوس قبل اسم المدينة
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget rotating clock",widget.contains(
            "rv.setTextColor(R.id.wClock,Themes.clockColorAtMinuteOfDay(minuteOfDay));"),true);
        is("widget minute of day",widget.contains(
            "cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE)"),true);
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("city no pin",main.contains("cityTv.setText(prefs.city);"),true);
        is("city pin gone",main.contains("cityTv.setText(\"📍"),false);
        System.out.println("WidgetClockColorTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
