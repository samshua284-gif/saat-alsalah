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
     *  المحفوظ عند العرض كما كانت */
    public static String display(String stored,String cityEn,boolean en){
        if(en&&cityEn!=null&&!cityEn.trim().isEmpty())
            return Lang.city(cityEn,true);
        return Lang.city(stored,en);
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
        return s.startsWith("محافظة ")||s.contains(" Governorate")
            ||s.contains(" County");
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
        String[] keys={"city","town","village","municipality","hamlet",
            "suburb","neighbourhood","quarter","city_district","district"};
        for(String k:keys){
            place=value(json,k);
            if(place!=null&&!place.trim().isEmpty()) break;
            place=null;
        }
        if(place==null){
            String type=value(json,"addresstype");
            if(type==null) type=value(json,"type");
            boolean locality=type!=null&&(
                type.equals("city")||type.equals("town")
                ||type.equals("village")||type.equals("hamlet")
                ||type.equals("municipality")||type.equals("suburb")
                ||type.equals("neighbourhood")||type.equals("quarter"));
            if(locality) place=value(json,"name");
        }
        if(place==null||place.trim().isEmpty()){
            String[] wide={"state","region","state_district"};
            for(String k:wide){
                place=value(json,k);
                if(place!=null&&!place.trim().isEmpty()) break;
                place=null;
            }
        }
        return compose(place,value(json,"country"),en);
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
