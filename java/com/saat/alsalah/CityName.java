package com.saat.alsalah;

/** اسم المدينة/المنطقة بعد لقطة GPS دون اتصال: أقرب مدينة عُمانية معروفة
 *  من قائمة داخلية (ليست قائمة إعدادات). داخل ٣٠ كم تُسمى المدينة،
 *  وداخل ١٥٠ كم «قرب كذا»، وأبعد من ذلك «موقعي (GPS)» بلا ادعاء.
 *  وإن أعطى Geocoder الهاتف اسمًا أدق استُعمل بدل هذا. */
public final class CityName {
    private CityName(){}
    static final Object[][] TOWNS={
        {"أدم",22.3833,57.5333},{"نزوى",22.9333,57.5333},{"منح",22.7833,57.5833},
        {"بهلاء",22.9667,57.3000},{"الحمراء",23.1167,57.2833},{"إزكي",22.9333,57.7667},
        {"سمائل",23.3000,58.0000},{"بدبد",23.4167,58.1167},{"مسقط",23.5880,58.3829},
        {"السيب",23.6833,58.1833},{"العامرات",23.4833,58.5000},{"قريات",23.2667,58.9167},
        {"بركاء",23.7000,57.8833},{"نخل",23.4000,57.8333},{"الرستاق",23.3900,57.4236},
        {"المصنعة",23.7667,57.6333},{"السويق",23.8500,57.4333},{"الخابورة",23.9667,57.0833},
        {"صحم",24.1667,56.8833},{"صحار",24.3461,56.7075},{"شناص",24.7333,56.4667},
        {"عبري",23.2257,56.5158},{"ينقل",23.6000,56.5500},{"ضنك",23.4500,56.2500},
        {"البريمي",24.2500,55.7833},{"محضة",24.4000,55.9667},{"خصب",26.1800,56.2500},
        {"إبراء",22.6833,58.5333},{"المضيبي",22.5500,58.1667},{"سناو",22.5833,58.0833},
        {"صور",22.5667,59.5289},{"الكامل والوافي",22.2167,59.1833},
        {"جعلان بني بو علي",22.0167,59.3167},{"مصيرة",20.6667,58.8833},
        {"محوت",20.4833,58.1833},{"الدقم",19.6667,57.7000},{"هيما",19.9500,56.2833},
        {"فهود",22.3333,56.5000},{"قرن علم",21.8833,57.0500},{"مقشن",19.5833,54.8167},
        {"شليم",18.2000,55.6500},{"صلالة",17.0151,54.0924},{"طاقة",17.0333,54.4000},
        {"مرباط",16.9833,54.6833},{"سدح",17.0500,55.0833},{"ثمريت",17.6667,54.0333},
    };
    /** أسماء المدن نفسها بالإنجليزية بنفس ترتيب TOWNS لعرضها في اللغة الإنجليزية */
    public static final String[] TOWNS_EN={"Adam","Nizwa","Manah","Bahla","Al Hamra","Izki","Samail","Bidbid","Muscat","Seeb","Al Amerat","Quriyat","Barka","Nakhal","Rustaq","Al Musannah","Al Suwaiq","Al Khabourah","Saham","Sohar","Shinas","Ibri","Yanqul","Dhank","Al Buraimi","Mahdah","Khasab","Ibra","Al Mudhaibi","Sinaw","Sur","Al Kamil Wal Wafi","Jalan Bani Bu Ali","Masirah","Mahout","Duqm","Haima","Fahud","Qarn Alam","Muqshin","Shaleem","Salalah","Taqah","Mirbat","Sadah","Thumrait"};
    /** تطبيع الاسم العربي للمطابقة: الهمزات والتشكيل لا يمنعان الترجمة
     *  (1.65: «ولاية أدم» من الترميز العكسي بقيت عربية في الإنجليزية) */
    static String norm(String s){
        if(s==null) return "";
        return s.trim().replaceAll("[\u064B-\u0652\u0670]","")
            .replace('أ','ا').replace('إ','ا').replace('آ','ا')
            .replace('ى','ي').replace('ة','ه');
    }
    /** الاسم الإنجليزي لمدينة معروفة، أو null إن لم تكن في القائمة */
    public static String englishName(String ar){
        String n=norm(ar);
        for(int i=0;i<TOWNS.length;i++)
            if(norm((String)TOWNS[i][0]).equals(n)) return TOWNS_EN[i];
        return null;
    }
    /** الاسم العربي لمدينة معروفة باسمها الإنجليزي، أو null */
    public static String arabicName(String en){
        if(en==null) return null;
        String n=en.trim();
        for(int i=0;i<TOWNS_EN.length;i++)
            if(TOWNS_EN[i].equalsIgnoreCase(n)) return (String)TOWNS[i][0];
        return null;
    }
    /** محافظات عُمان بالإنجليزية لترجمة «محافظة كذا» في اسم الموقع */
    static final String[][] GOVS={
        {"الداخلية","Al Dakhiliyah"},{"مسقط","Muscat"},{"ظفار","Dhofar"},
        {"البريمي","Al Buraimi"},{"شمال الباطنة","North Al Batinah"},
        {"جنوب الباطنة","South Al Batinah"},{"شمال الشرقية","North Al Sharqiyah"},
        {"جنوب الشرقية","South Al Sharqiyah"},{"الظاهرة","Al Dhahirah"},
        {"الوسطى","Al Wusta"},{"مسندم","Musandam"}};
    public static String governorateEn(String ar){
        String n=norm(ar);
        for(String[] g:GOVS) if(norm(g[0]).equals(n)) return g[1];
        return null;
    }
    public static String governorateAr(String en){
        if(en==null) return null;
        for(String[] g:GOVS) if(g[1].equalsIgnoreCase(en.trim())) return g[0];
        return null;
    }
    public static String nearest(double lat,double lng){
        String best=null; double bd=Double.MAX_VALUE;
        for(Object[] t:TOWNS){
            double d=GpsFix.haversineMeters(lat,lng,(Double)t[1],(Double)t[2]);
            if(d<bd){ bd=d; best=(String)t[0]; }
        }
        if(bd<=30000) return best+" (GPS)";
        if(bd<=150000) return "قرب "+best+" (GPS)";
        return GpsFix.cityName();
    }
    /** اسم الإحداثيات المدخلة يدويًا: أقرب مدينة معروفة بلا لاحقة GPS،
     *  وبعيدًا عن عُمان «موقعي» بلا ادعاء */
    public static String manualName(double lat,double lng){
        String n=nearest(lat,lng);
        if(n.equals(GpsFix.cityName())) return "موقعي";
        return n.replace(" (GPS)","");
    }
    /** شفاء اسم محفوظ عام («موقعي»): إن كانت الإحداثيات المحفوظة قرب مدينة
     *  معروفة ظهر اسمها فورًا في اللوحة والودجت دون إعادة تحديد الموقع،
     *  وإن بقيت بعيدة بقي الاسم العام كما هو. الاسم الحقيقي لا يُمس. */
    public static String heal(String stored,double lat,double lng){
        if(stored==null) return manualName(lat,lng);
        boolean generic=stored.equals("موقعي")||stored.equals(GpsFix.cityName());
        if(!generic) return stored;
        String n=nearest(lat,lng);
        if(n.equals(GpsFix.cityName())) return stored;
        return stored.equals("موقعي")?n.replace(" (GPS)",""):n;
    }
}
