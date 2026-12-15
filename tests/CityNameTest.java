import com.saat.alsalah.CityName;
public class CityNameTest {
    static int pass=0, fail=0;
    static void eq(String name,String got,String want){
        if(got.equals(want)){pass++;}else{fail++;System.out.println("FAIL "+name+" got="+got+" want="+want);}
    }
    public static void main(String[] a){
        eq("adam",CityName.nearest(22.3833,57.5333),"أدم (GPS)");
        eq("near adam 10km",CityName.nearest(22.4733,57.5333),"أدم (GPS)");
        eq("muscat",CityName.nearest(23.5880,58.3829),"مسقط (GPS)");
        eq("salalah",CityName.nearest(17.0151,54.0924),"صلالة (GPS)");
        // صحراء بين أدم وهيما: قرب أقرب مدينة معروفة لا اسمًا مدعى
        String desert=CityName.nearest(21.2,56.9);
        eq("desert near",desert.startsWith("قرب ")?"near":desert,"near");
        // بعيد عن عُمان كلها: لا ادعاء
        eq("far",CityName.nearest(24.7136,46.6753),"موقعي (GPS)");
        // 1.34: إحداثيات يدوية قرب أدم تُسمى أدم بلا لاحقة GPS، والبعيدة موقعي
        eq("manual adam",CityName.manualName(22.40,57.55),"أدم");
        eq("manual far",CityName.manualName(24.7136,46.6753),"موقعي");
        // 1.34: اسم عام محفوظ يُشفى من الإحداثيات المحفوظة فورًا
        eq("heal manual",CityName.heal("موقعي",22.3833,57.5333),"أدم");
        eq("heal gps",CityName.heal("موقعي (GPS)",22.3833,57.5333),"أدم (GPS)");
        eq("heal far kept",CityName.heal("موقعي",24.7136,46.6753),"موقعي");
        eq("heal real kept",CityName.heal("نزوى (GPS)",22.3833,57.5333),"نزوى (GPS)");
        System.out.println("CityNameTest pass="+pass+" fail="+fail);
        if(fail>0) System.exit(1);
    }
}
