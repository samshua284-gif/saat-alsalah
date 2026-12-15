import java.nio.file.*;
public class AdhanScreenOffTest {
    static int pass=0, fail=0;
    static void is(String name,boolean got,boolean want){
        if(got==want){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a) throws Exception {
        String base=a.length>0?a[0]:".";
        String svc=Files.readString(Path.of(base+"/java/com/saat/alsalah/AdhanService.java"));
        // 1.52: إطفاء الشاشة أثناء الأذان يوقفه فورًا (زر الطاقة يطفئها)
        is("screen off receiver",svc.contains(
            "new IntentFilter(Intent.ACTION_SCREEN_OFF)"),true);
        is("screen off stops service",svc.contains(
            "if(Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) stopSelf();"),true);
        is("only screen off, not on",svc.contains("ACTION_SCREEN_ON"),false);
        int reg=svc.indexOf("registerScreenOffReceiver();");
        int start=svc.indexOf("player.start()");
        is("registered before playback starts",reg>=0&&reg<start,true);
        is("registered once guarded",svc.contains(
            "if(screenOffRegistered) return;"),true);
        is("unregistered on destroy",svc.contains(
            "unregisterScreenOffReceiver();\n        playing=false;"),true);
        is("not exported on android 13+",svc.contains(
            "registerReceiver(screenOffReceiver,f,Context.RECEIVER_NOT_EXPORTED)"),true);
        // مسار الإشعار الاحتياطي: إطفاء الشاشة يلغي الإشعار وصوته
        is("fallback screen off cancels",svc.contains("nm.cancel(200); cleanup.run();"),true);
        is("fallback cleanup once",svc.contains("if(cleaned[0]) return; cleaned[0]=true;"),true);
        is("fallback cleanup timed",svc.contains("postDelayed(cleanup,35000)"),true);
        System.out.println("AdhanScreenOffTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
