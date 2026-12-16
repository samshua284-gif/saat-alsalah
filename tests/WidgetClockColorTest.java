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
        int C=Themes.CLOCK_PICTURE_MIDDLE, Y=Themes.CLOCK_CREAM_YELLOW, B=Themes.CLOCK_LIGHT_BLUE;
        // القيم نفسها: لون صورة Hilal الأوسط D0B09A (1.51 بديلًا عن الخوخي الفاتح)، والأصفر الكريمي والأزرق الفاتح كما كانا
        eq("picture middle value",C,0xFFD0B09A);
        eq("cream yellow value",Y,0xFFDCC791);
        eq("light blue value",B,0xFFADD8E6);
        // 1.53: علامة العدّاد وحدها أبيض شفاف باللغتين (ألفا 99)
        eq("clock marker transparent white value",Themes.CLOCK_MARKER_WHITE_TRANSPARENT,0x99FFFFFF);
        // التناوب كل ربع ساعة: لون الصورة الأوسط ← أصفر كريمي ← أزرق فاتح ← لون الصورة الأوسط
        eq("00:00 light peach",Themes.clockColorAtMinuteOfDay(0),C);
        eq("00:14 light peach",Themes.clockColorAtMinuteOfDay(14),C);
        eq("00:15 cream yellow",Themes.clockColorAtMinuteOfDay(15),Y);
        eq("00:29 cream yellow",Themes.clockColorAtMinuteOfDay(29),Y);
        eq("00:30 light blue",Themes.clockColorAtMinuteOfDay(30),B);
        eq("00:44 light blue",Themes.clockColorAtMinuteOfDay(44),B);
        eq("00:45 light peach again",Themes.clockColorAtMinuteOfDay(45),C);
        eq("01:00 cream yellow",Themes.clockColorAtMinuteOfDay(60),Y);
        eq("01:15 light blue",Themes.clockColorAtMinuteOfDay(75),B);
        eq("01:30 light peach",Themes.clockColorAtMinuteOfDay(90),C);
        // آخر اليوم ثم منتصف الليل يستمر التناوب بلا قفزة
        eq("23:45 light blue",Themes.clockColorAtMinuteOfDay(23*60+45),B);
        eq("23:59 light blue",Themes.clockColorAtMinuteOfDay(1439),B);
        eq("wrap 1440 light peach",Themes.clockColorAtMinuteOfDay(1440),C);
        // الألوان الثلاثة متميزة فعلًا، ولا قرمزي ولا أصفر ولا أحمر ولا أخضر فاتح قديمين في التناوب
        is("colors distinct",C!=Y&&Y!=B&&C!=B,true);
        is("no light brown in rotation",C!=0xFFD2A679&&Y!=0xFFD2A679&&B!=0xFFD2A679,true);
        is("no old red in rotation",C!=0xFFFF2A2A&&Y!=0xFFFF2A2A&&B!=0xFFFF2A2A,true);
        is("no old light green in rotation",C!=0xFF90EE90&&Y!=0xFF90EE90&&B!=0xFF90EE90,true);
        is("no crimson in rotation",C!=0xFFDC143C&&Y!=0xFFDC143C&&B!=0xFFDC143C,true);
        is("no old yellow in rotation",C!=0xFFFFD400&&Y!=0xFFFFD400&&B!=0xFFFFD400,true);
        // حرف الصباح/المساء: «ص» قبل الظهر و«م» من الظهر
        eqs("00 marker",Themes.amPmMarker(0),"ص");
        eqs("05 marker",Themes.amPmMarker(5),"ص");
        eqs("11 marker",Themes.amPmMarker(11),"ص");
        eqs("12 marker",Themes.amPmMarker(12),"م");
        eqs("17 marker",Themes.amPmMarker(17),"م");
        eqs("23 marker",Themes.amPmMarker(23),"م");
        // الودجت يستعمل التناوب للعدّاد ويضع العلامة وحدها أبيض شفاف، واللوحة بلا دبوس
        String widget=Files.readString(Path.of(base+"/java/com/saat/alsalah/PrayerWidget.java"));
        is("widget rotating clock",widget.contains(
            "rv.setTextColor(R.id.wClock,clockColor);"),true);
        is("widget minute of day",widget.contains(
            "cal.get(Calendar.HOUR_OF_DAY)*60+cal.get(Calendar.MINUTE)"),true);
        is("widget marker text",widget.contains(
            "rv.setTextViewText(R.id.wAmPm,Lang.amPm(cal.get(Calendar.HOUR_OF_DAY),en));"),true);
        is("widget marker transparent white",widget.contains(
            "rv.setTextColor(R.id.wAmPm,Themes.CLOCK_MARKER_WHITE_TRANSPARENT);"),true);
        // 1.53: حجم العلامة الحالي كما هو بلا تغيير
        is("widget marker size unchanged",widget.contains(
            "WidgetSize.scaledSp(WidgetSize.amPmSp(size,en),fit,en)"),true);
        is("widget marker not rotating",widget.contains(
            "rv.setTextColor(R.id.wAmPm,clockColor);"),false);
        String main=Files.readString(Path.of(base+"/java/com/saat/alsalah/MainActivity.java"));
        is("city no pin",main.contains("cityTv.setText(Lang.city(prefs.city,en));"),true);
        is("city pin gone",main.contains("cityTv.setText(\"📍"),false);
        // التخطيطات الثلاثة: الساعة أولًا في صف RTL فيقع الحرف يسار التوقيت،
        // والساعة ١٢ ساعة دائمًا حتى يصح الحرف، ولونها الابتدائي لون الصورة الأوسط
        // وعلامتها الابتدائية أبيض شفاف وحدها وبحجمها الحالي (1.53)
        for(String name:new String[]{"widget.xml","widget_medium.xml","widget_small.xml"}){
            String layout=Files.readString(Path.of(base+"/res/layout/"+name));
            is(name+" marker left of clock",
                layout.indexOf("@+id/wClock")>=0
                &&layout.indexOf("@+id/wClock")<layout.indexOf("@+id/wAmPm"),true);
            is(name+" marker gap on clock side",
                layout.contains("android:layout_marginStart=\"6dp\"")
                &&!layout.contains("android:layout_marginEnd=\"6dp\""),true);
            is(name+" rtl row",layout.contains("android:layoutDirection=\"rtl\""),true);
            // 1.14: العدّاد نص يُكتب بـLang.clockText (١٢ ساعة دائمًا
            // بأرقام لغة العرض) لا TextClock بأرقام لغة الهاتف
            is(name+" 12h always",!layout.contains("TextClock")
                &&!layout.contains("format12Hour"),true);
            is(name+" no 24h format",layout.contains("HH:mm"),false);
            is(name+" picture middle initial",layout.contains("android:textColor=\"#D0B09A\""),true);
            is(name+" marker transparent white initial",layout.contains(
                "android:layout_marginStart=\"6dp\" android:textColor=\"#99FFFFFF\""),true);
            is(name+" marker size unchanged",layout.contains(
                "android:textSize=\""+("24".equals(name)?"24":name.contains("medium")?"21":name.contains("small")?"16":"24")+"sp\" android:textStyle=\"bold\"/>"),true);
            is(name+" no light brown",layout.toUpperCase().contains("#D2A679"),false);
            is(name+" no crimson",layout.toUpperCase().contains("#DC143C"),false);
            is(name+" no old red",layout.contains("#FF2A2A"),false);
            is(name+" no light green",layout.toUpperCase().contains("#90EE90"),false);
        }
        System.out.println("WidgetClockColorTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
