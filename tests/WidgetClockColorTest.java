import com.saat.alsalah.Themes;
import java.nio.file.*;
public class WidgetClockColorTest {
    static int pass=0, fail=0;
    static void eq(String name,int got,int want){
        if(got==want){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+Integer.toHexString(got)
                +" want="+Integer.toHexString(want));}
    }
    static void eqs(String name,String got,String want){
        if(got.equals(want)){pass++;}else{fail++;
            System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        int C=Themes.CLOCK_CRIMSON, Y=Themes.CLOCK_YELLOW, B=Themes.CLOCK_LIGHT_BLUE;
        // القيم نفسها: قرمزي وأزرق فاتح قياسيان، والأصفر كما كان
        eq("crimson value",C,0xFFDC143C);
        eq("yellow value",Y,0xFFFFD400);
        eq("light blue value",B,0xFFADD8E6);
        // التناوب كل ربع ساعة: قرمزي ← أصفر ← أزرق فاتح ← قرمزي
        eq("00:00 crimson",Themes.clockColorAtMinuteOfDay(0),C);
        eq("00:14 crimson",Themes.clockColorAtMinuteOfDay(14),C);
        eq("00:15 yellow",Themes.clockColorAtMinuteOfDay(15),Y);
        eq("00:29 yellow",Themes.clockColorAtMinuteOfDay(29),Y);
        eq("00:30 light blue",Themes.clockColorAtMinuteOfDay(30),B);
        eq("00:44 light blue",Themes.clockColorAtMinuteOfDay(44),B);
        eq("00:45 crimson again",Themes.clockColorAtMinuteOfDay(45),C);
        eq("01:00 yellow",Themes.clockColorAtMinuteOfDay(60),Y);
        eq("01:15 light blue",Themes.clockColorAtMinuteOfDay(75),B);
        eq("01:30 crimson",Themes.clockColorAtMinuteOfDay(90),C);
        // آخر اليوم ثم منتصف الليل يستمر التناوب بلا قفزة
        eq("23:45 light blue",Themes.clockColorAtMinuteOfDay(23*60+45),B);
        eq("23:59 light blue",Themes.clockColorAtMinuteOfDay(1439),B);
        eq("wrap 1440 crimson",Themes.clockColorAtMinuteOfDay(1440),C);
        // الألوان الثلاثة متميزة فعلًا، ولا أحمر ولا أخضر فاتح قديمين في التناوب
        is("colors distinct",C!=Y&&Y!=B&&C!=B,true);
        is("no old red in rotation",C!=0xFFFF2A2A&&Y!=0xFFFF2A2A&&B!=0xFFFF2A2A,true);
        is("no old light green in rotation",C!=0xFF90EE90&&Y!=0xFF90EE90&&B!=0xFF90EE90,true);
        // حرف الصباح/المساء: «ص» قبل الظهر و«م» من الظهر
        eqs("00 marker",Themes.amPmMarker(0),"ص");
        eqs("05 marker",Themes.amPmMarker(5),"ص");
        eqs("11 marker",Themes.amPmMarker(11),"ص");
        eqs("12 marker",Themes.amPmMarker(12),"م");
        eqs("17 marker",Themes.amPmMarker(17),"م");
        eqs("23 marker",Themes.amPmMarker(23),"م");
        // الودجت يستعمل التناوب ويضع الحرف بلون الساعة، واللوحة بلا دبوس
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget rotating clock",widget.contains(
            "rv.setTextColor(R.id.wClock,clockColor);"),true);
        is("widget minute of day",widget.contains(
            "cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE)"),true);
        is("widget marker text",widget.contains(
            "rv.setTextViewText(R.id.wAmPm,Themes.amPmMarker(cal.get(Calendar.HOUR_OF_DAY)));"),true);
        is("widget marker color",widget.contains(
            "rv.setTextColor(R.id.wAmPm,clockColor);"),true);
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("city no pin",main.contains("cityTv.setText(prefs.city);"),true);
        is("city pin gone",main.contains("cityTv.setText(\"📍"),false);
        // التخطيطات الثلاثة: الساعة أولًا في صف RTL فيقع الحرف يسار التوقيت،
        // والساعة ١٢ ساعة دائمًا حتى يصح الحرف، ولونها الابتدائي قرمزي
        for(String name:new String[]{"widget.xml","widget_medium.xml","widget_small.xml"}){
            String layout=Files.readString(Path.of(base+"/res/layout/"+name));
            is(name+" marker left of clock",
                layout.indexOf("@+id/wClock")>=0
                &&layout.indexOf("@+id/wClock")<layout.indexOf("@+id/wAmPm"),true);
            is(name+" marker gap on clock side",
                layout.contains("android:layout_marginStart=\"6dp\"")
                &&!layout.contains("android:layout_marginEnd=\"6dp\""),true);
            is(name+" rtl row",layout.contains("android:layoutDirection=\"rtl\""),true);
            is(name+" 12h always",layout.contains("android:format24Hour=\"h:mm\"")
                &&layout.contains("android:format12Hour=\"h:mm\""),true);
            is(name+" no 24h format",layout.contains("HH:mm"),false);
            is(name+" crimson initial",layout.contains("android:textColor=\"#DC143C\""),true);
            is(name+" no old red",layout.contains("#FF2A2A"),false);
            is(name+" no light green",layout.toUpperCase().contains("#90EE90"),false);
        }
        System.out.println("WidgetClockColorTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
