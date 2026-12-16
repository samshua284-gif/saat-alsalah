package com.saat.alsalah;
import java.util.*;
import java.util.regex.*;
/** تنظيف الإحداثيات الملصقة (1.54): اللصق كان يمر بمصفاة الأرقام
 *  فيُحذف الفاصل بين خط العرض وخط الطول ويلتصق الرقمان فيُرفض،
 *  أو لا يصل شيء. هنا يُستخرج الرقمان من أي نص ملصق كما هو:
 *  «22.9333, 57.5333» أو بمسافة أو بأرقام عربية مشرقية. */
public final class CoordInput {
    private CoordInput(){}
    /** الأرقام الموجودة في النص بعد تطبيع الأرقام العربية والفواصل. */
    public static List<String> numbers(String s){
        List<String> out=new ArrayList<>();
        if(s==null) return out;
        StringBuilder b=new StringBuilder();
        for(char c:s.toCharArray()){
            if(c>='٠'&&c<='٩') b.append((char)('0'+c-'٠'));
            else if(c>='۰'&&c<='۹') b.append((char)('0'+c-'۰'));
            else if(c=='٫') b.append('.');
            else if(c=='٬') { /* فاصل آلاف يُحذف */ }
            else if(c=='−'||c=='–') b.append('-');
            else b.append(c);
        }
        Matcher m=Pattern.compile("-?\\d+(?:\\.\\d+)?").matcher(b);
        while(m.find()) out.add(m.group());
        return out;
    }
    /** نص ملصق فيه رقمان فأكثر: الأول خط عرض والثاني خط طول،
     *  وإلا null فيعامل كإدخال عادي لحقل واحد. */
    public static String[] pair(String s){
        List<String> n=numbers(s);
        return n.size()>=2?new String[]{n.get(0),n.get(1)}:null;
    }
    /** رقم واحد نظيف من نص ملصق، أو null إن لا رقم فيه. */
    public static String single(String s){
        List<String> n=numbers(s);
        return n.isEmpty()?null:n.get(0);
    }
}
