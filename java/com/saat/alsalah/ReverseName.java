package com.saat.alsalah;

/** 1.55: اسم موقع الإحداثيات اليدوية لبلد آخر بالترميز العكسي أونلاين
 *  عند الإدخال (Nominatim بلغة التطبيق)، ويُحفظ الاسم فيعمل بعدها دون
 *  اتصال في اللوحة والودجت. إن فشل الجلب بقي «موقعي» بلا اختراع.
 *  دوال نقية لاختبارها على المضيف: بناء الرابط وتحليل الرد وتركيب الاسم. */
public final class ReverseName {
    private ReverseName(){}

    /** 1.68: اسم مكان بلد آخر حُفظ بلغة واحدة (العربية عند إدخاله
     *  والتطبيق عربي) بقي عربيًا في اللوحة والودجت الإنجليزيين لأن
     *  ترجمة العرض تعرف مدن عُمان وحدها. صار الاسم يُجلب ويُحفظ
     *  باللغتين، والمحفوظ القديم يُشفى بجلب لغة العرض الناقصة. */
    public static boolean hasArabic(String s){
        if(s==null) return false;
        for(char c:s.toCharArray())
            if(c>='\u0600'&&c<='\u06FF') return true;
        return false;
    }
    /** لغة العرض ناقصة الاسم: إنجليزية بلا اسم إنجليزي محفوظ والاسم
     *  العربي لا تترجمه قائمة المدن، أو عربية والاسم المحفوظ إنجليزي
     *  مجهول. المعروف من مدن عُمان يُترجم عند العرض فلا جلب له. */
    public static boolean needsName(String stored,String cityEn,boolean en){
        if(isGeneric(stored)) return false;
        if(en) return (cityEn==null||cityEn.trim().isEmpty())
            &&hasArabic(Lang.city(stored,true));
        // فاصلة الوصل العربية وحدها لا تعني أن الاسم عربي
        return !hasArabic(Lang.city(stored,false).replace("،",""));
    }
    /** اسم العرض: الإنجليزي المحفوظ في الإنجليزية، وإلا ترجمة
     *  المحفوظ عند العرض كما كانت.
     *  1.72: اسم محفوظ محافظةً واسعة وحدها (بلاغ Hilal: بقيت
     *  المحافظة البعيدة معروضة بعد 1.71 لأن شفاء الفتح يعتمد
     *  نجاح الجلب) لا يُعرض كأنه المكان أبدًا، ولو فشل الجلب أو
     *  لا اتصال: يُعرض البلد وحده بصدق حتى يصل الاسم الأقرب،
     *  في اللوحة والودجت وكل الأماكن. */
    public static String display(String stored,String cityEn,boolean en){
        String raw=en&&cityEn!=null&&!cityEn.trim().isEmpty()
            ?cityEn:stored;
        if(isCountyOnly(raw)){
            String country=countryPart(raw);
            if(country!=null) return Lang.city(country,en);
            // المحفوظ بلغة أخرى: بلده من الاسم الآخر إن وُجد
            String other=raw==stored?cityEn:stored;
            country=countryPart(other);
            if(country!=null) return Lang.city(country,en);
            return en?"My location":"موقعي";
        }
        return Lang.city(raw,en);
    }
    /** البلد وحده من «مكان، بلد» أو null إن لا فاصلة */
    static String countryPart(String s){
        if(s==null) return null;
        String t=s.trim();
        if(t.endsWith("(GPS)")) t=t.substring(0,t.length()-5).trim();
        int i=Math.max(t.lastIndexOf('،'),t.lastIndexOf(','));
        if(i<0||i==t.length()-1) return null;
        String c=t.substring(i+1).trim();
        return c.isEmpty()?null:c;
    }

    /** الاسم العام الذي لا يسمّي مكانًا بعينه */
    public static boolean isGeneric(String stored){
        return stored==null||stored.trim().isEmpty()
            ||stored.trim().equals("موقعي")
            ||stored.trim().equals(GpsFix.cityName());
    }

    public static String url(double lat,double lng,boolean en){
        // 1.71: zoom=10 كان يرجع بالمحافظة الواسعة وحدها في الصحراء
        // فظهرت مدينة بعيدة كأنها المكان؛ أدق مستوى متاح يرجع بأقرب
        // مكان مسمى في العنوان إن وُجد
        return "https://nominatim.openstreetmap.org/reverse?format=jsonv2"
            +"&zoom=18&addressdetails=1&accept-language="+(en?"en":"ar")
            +"&lat="+lat+"&lon="+lng;
    }

    /** 1.71: اسم محفوظ هو محافظة/مقاطعة واسعة وحدها (لا مدينة قريبة):
     *  يُعاد جلبه عند الفتح فيُستبدل بأقرب مكان أو بالمنطقة الأوسع
     *  بصدق، لا بمدينة بعيدة تحمل اسم المحافظة */
    public static boolean isCountyOnly(String stored){
        if(stored==null) return false;
        String s=stored.trim();
        if(s.endsWith("(GPS)")) s=s.substring(0,s.length()-5).trim();
        // المقطع الأول وحده هو المكان المدّعى؛ «ولاية كذا، محافظة
        // كذا» مكانها الولاية القريبة فلا تُعد محافظةً وحدها
        int i=s.length();
        int a=s.indexOf('،'); if(a>=0) i=Math.min(i,a);
        int b=s.indexOf(','); if(b>=0) i=Math.min(i,b);
        String first=s.substring(0,i).trim();
        String low=first.toLowerCase(java.util.Locale.US);
        return first.startsWith("محافظة ")
            ||low.endsWith(" governorate")||low.endsWith(" county")
            ||low.startsWith("county of ");
    }
    public static boolean needsRefine(String stored,String cityEn){
        return isCountyOnly(stored)||isCountyOnly(cityEn);
    }

    /** «المدينة، الدولة» (الدولة تُحذف لعُمان فلا يتغير اسم مدنها)،
     *  أو أيهما وُجد، أو null إن لا شيء */
    public static String compose(String place,String country,boolean en){
        String p=place==null?"":place.trim();
        String c=country==null?"":country.trim();
        if(c.equals("عُمان")||c.equals("عمان")||c.equalsIgnoreCase("Oman")) c="";
        if(p.isEmpty()) return c.isEmpty()?null:c;
        if(c.isEmpty()||p.contains(c)) return p;
        return p+(en?", ":"، ")+c;
    }

    /** اسم من رد Nominatim: حقل name أولًا ثم مدينة/بلدة/قرية… من العنوان،
     *  مع الدولة. رد خطأ أو فارغ يعطي null فلا يُخترع اسم. */
    public static String parse(String json,boolean en){
        if(json==null||json.trim().isEmpty()) return null;
        if(json.contains("\"error\"")) return null;
        // 1.71: أقرب مكان مسمى في العنوان أولًا؛ حقل name وحده كان
        // اسم المحافظة الواسعة في الصحراء فبدت مدينتها البعيدة هي
        // المكان. إن لا مكان قريب فالمنطقة/الولاية الأوسع بصدق،
        // لا المحافظة التي تحمل اسم مدينة بعيدة
        String place=null;
        // 1.73: municipality/city_district/district حدود إدارية
        // واسعة قد تحمل اسم بلدة بعيدة عن الإحداثية (بلاغ Hilal:
        // ظهر اسم بعيد والأقرب بلدة أخرى)، فلا تُؤخذ مكانًا؛
        // المستوطنة المسماة وحدها، وإلا المنطقة الأوسع بصدق
        String[] keys={"city","town","village","hamlet",
            "suburb","neighbourhood","quarter","isolated_dwelling"};
        for(String k:keys){
            place=value(json,k);
            // 1.72: المحافظة الواسعة قد تأتي في أي حقل (مدينة أو
            // حي أو مقاطعة) لا في county وحده، فتُتخطى أينما جاءت
            if(place!=null&&!place.trim().isEmpty()
                    &&!isCountyOnly(place)) break;
            place=null;
        }
        if(place==null){
            String type=value(json,"addresstype");
            if(type==null) type=value(json,"type");
            boolean locality=type!=null&&(
                type.equals("city")||type.equals("town")
                ||type.equals("village")||type.equals("hamlet")
                ||type.equals("suburb")
                ||type.equals("neighbourhood")||type.equals("quarter"));
            if(locality) place=value(json,"name");
            if(place!=null&&isCountyOnly(place)) place=null;
        }
        if(place==null||place.trim().isEmpty()){
            String[] wide={"state","region","state_district"};
            for(String k:wide){
                place=value(json,k);
                if(place!=null&&!place.trim().isEmpty()
                        &&!isCountyOnly(place)) break;
                place=null;
            }
        }
        return compose(place,value(json,"country"),en);
    }


    /** 1.73: أقرب مكان مسمّى فعلًا حول الإحداثية من OpenStreetMap
     *  (Overpass): الترميز العكسي وحده يرجع بالحد الإداري المحتوي
     *  ولو كان اسم بلدة بعيدة، لا بأقرب بلدة/قرية/هجرة. يُجلب عند
     *  الإدخال/الشفاء وحده ويُحفظ، فيعمل بعدها دون اتصال. */
    public static String nearestUrl(double lat,double lng){
        String[] urls=nearestUrls(lat,lng);
        return urls.length==0?null:urls[0];
    }
    /** 1.74: روابط بحث الأقرب: الخادم الأول ومرآته، والأماكن
     *  1.75: مرآة ثالثة ومهلة بحث أقصر، وتتسابق كلها بالتوازي
     *  عقدًا وطرقًا وعلاقات بمراكزها — بلدة مرسومة حدودًا لا
     *  عقدة كانت تفوت البحث فيبقى المكان بلا اسم */
    public static String[] nearestUrls(double lat,double lng){
        String q="[out:json][timeout:8];(nwr[\"place\"~"
            +"\"^(city|town|village|hamlet|suburb|neighbourhood"
            +"|quarter|isolated_dwelling)$\"](around:60000,"
            +lat+","+lng+"););out center tags;";
        try{
            String data=java.net.URLEncoder.encode(q,"UTF-8");
            return new String[]{
                "https://overpass-api.de/api/interpreter?data="+data,
                "https://overpass.kumi.systems/api/interpreter?data="+data,
                "https://overpass.private.coffee/api/interpreter?data="+data};
        }catch(Exception e){ return new String[0]; }
    }
    /** أقرب اسم من رد Overpass بلغة التطبيق، أو null إن لا مكان
     *  مسمى داخل ستين كيلومترًا فلا يُخترع اسم */
    public static String parseNearest(String json,double lat,double lng,
            boolean en){
        if(json==null||json.trim().isEmpty()) return null;
        java.util.regex.Matcher m=java.util.regex.Pattern.compile(
            "\"lat\"\\s*:\\s*(-?[0-9.]+)\\s*,\\s*\"lon\"\\s*:\\s*(-?[0-9.]+)")
            .matcher(json);
        String best=null; double bestKm=60.0;
        while(m.find()){
            double la,ln;
            try{ la=Double.parseDouble(m.group(1));
                 ln=Double.parseDouble(m.group(2)); }
            catch(Exception e){ continue; }
            int end=Math.min(json.length(),m.end()+2500);
            String seg=json.substring(m.end(),end);
            int next=seg.indexOf("\"lat\"");
            if(next>0) seg=seg.substring(0,next);
            String name=en?value(seg,"name:en"):value(seg,"name:ar");
            if(name==null||name.trim().isEmpty()) name=value(seg,"name");
            if(name==null||name.trim().isEmpty()||isCountyOnly(name))
                continue;
            if(en&&hasArabic(name)&&value(seg,"name:en")==null) continue;
            double dLat=Math.toRadians(la-lat), dLng=Math.toRadians(ln-lng);
            double h=Math.sin(dLat/2)*Math.sin(dLat/2)
                +Math.cos(Math.toRadians(lat))*Math.cos(Math.toRadians(la))
                *Math.sin(dLng/2)*Math.sin(dLng/2);
            double km=6371.0*2*Math.asin(Math.min(1,Math.sqrt(h)));
            if(km<bestKm){ bestKm=km; best=name.trim(); }
        }
        return best;
    }
    /** البلد من رد Nominatim لتركيبه مع أقرب مكان مسمى */
    public static String country(String json){
        return json==null?null:value(json,"country");
    }

    /** قيمة نصية لمفتاح في JSON بسيط، مع فك هروب اليونيكود وغيره */
    static String value(String json,String key){
        String needle="\""+key+"\"";
        int i=json.indexOf(needle);
        while(i>=0){
            int colon=json.indexOf(':',i+needle.length());
            if(colon<0) return null;
            int j=colon+1;
            while(j<json.length()&&Character.isWhitespace(json.charAt(j))) j++;
            if(j<json.length()&&json.charAt(j)=='"'){
                StringBuilder sb=new StringBuilder();
                for(int k=j+1;k<json.length();k++){
                    char ch=json.charAt(k);
                    if(ch=='\\'&&k+1<json.length()){
                        char e=json.charAt(++k);
                        if(e=='u'&&k+4<json.length()){
                            try{
                                sb.append((char)Integer.parseInt(
                                    json.substring(k+1,k+5),16));
                                k+=4;
                            }catch(NumberFormatException ex){ sb.append('u'); }
                        }else if(e=='n') sb.append('\n');
                        else if(e=='t') sb.append('\t');
                        else sb.append(e);
                    }else if(ch=='"'){
                        return sb.toString();
                    }else sb.append(ch);
                }
                return null;
            }
            i=json.indexOf(needle,i+needle.length());
        }
        return null;
    }
}
