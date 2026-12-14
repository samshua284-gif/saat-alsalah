import com.saat.alsalah.GpsFix;
public class GpsFixTest {
    static int pass=0, fail=0;
    static void eq(String name,long got,long want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a){
        // اختيار المزوّد: GPS أولًا، ثم الشبكة، والمطفأ لا شيء
        eq("gps+network",GpsFix.chooseProvider(true,true),GpsFix.GPS);
        eq("gps only",GpsFix.chooseProvider(true,false),GpsFix.GPS);
        eq("network only",GpsFix.chooseProvider(false,true),GpsFix.NETWORK);
        eq("location off",GpsFix.chooseProvider(false,false),GpsFix.NONE);
        // إحداثيات أدم صالحة، والخارجة عن النطاق و0,0 مرفوضة
        is("adam valid",GpsFix.validCoords(22.3833,57.5333),true);
        is("lat out",GpsFix.validCoords(91,57),false);
        is("lng out",GpsFix.validCoords(22,181),false);
        is("zero zero",GpsFix.validCoords(0,0),false);
        is("nan",GpsFix.validCoords(Double.NaN,57),false);
        // حديث دقيق يُستعمل فورًا، والقديم أو الغامض لا
        is("fresh",GpsFix.isFresh(22.38,57.53,30*1000,20),true);
        is("stale not fresh",GpsFix.isFresh(22.38,57.53,10*60*1000,20),false);
        is("vague not fresh",GpsFix.isFresh(22.38,57.53,30*1000,5000),false);
        // الاحتياط: آخر موقع معروف قبل ساعات يصلح، وقبل يوم لا
        is("fallback 1h",GpsFix.isUsableFallback(22.38,57.53,60*60*1000,500),true);
        is("fallback 1d",GpsFix.isUsableFallback(22.38,57.53,24*60*60*1000L,500),false);
        is("fallback vague",GpsFix.isUsableFallback(22.38,57.53,60*1000,50000),false);
        // الأفضل: الأحدث كثيرًا، وإلا الأدق
        is("newer wins",GpsFix.isBetter(0,100,10*60*1000,10),true);
        is("older loses",GpsFix.isBetter(10*60*1000,10,0,100),false);
        is("accurate wins",GpsFix.isBetter(60*1000,10,60*1000,100),true);
        is("first fix",GpsFix.isBetter(60*1000,100,-1,0),true);
        // الانتقال: أدم إلى نزوى مسافة معتبرة، وكيلومتر واحد لا
        double adamNizwa=GpsFix.haversineMeters(22.3833,57.5333,22.9333,57.5333);
        is("adam-nizwa ~61km",adamNizwa>55000&&adamNizwa<67000,true);
        is("moved to nizwa",GpsFix.movedEnough(22.3833,57.5333,22.9333,57.5333),true);
        is("1km not enough",GpsFix.movedEnough(22.3833,57.5333,22.3923,57.5333),false);
        is("6km enough",GpsFix.movedEnough(22.3833,57.5333,22.4373,57.5333),true);
        is("same place",GpsFix.movedEnough(22.3833,57.5333,22.3833,57.5333),false);
        System.out.println("GpsFixTest PASS="+pass+" FAIL="+fail);
        if(fail>0) System.exit(1);
    }
}
