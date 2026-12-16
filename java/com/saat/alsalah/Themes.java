package com.saat.alsalah;

/** سمات «ساعة الصلاة» الأربع كسمات حُلّة الكتاب: الصحراوي، التراثي، الليلي، العصري.
 *  تُختار بمربعات ملوّنة بلا تسميات، وتنعكس في لوحة التطبيق والودجت.
 *  ألوان صريحة بلا اعتماد على أندرويد ليُختبر منطقها على المضيف. */
public final class Themes {
    public static final int DESERT=0, HERITAGE=1, NIGHT=2, MODERN=3, COUNT=4;

    public final int outer, boardTop, boardMid, boardBot, boardStroke;
    public final int ink, accent, muted;
    public final int ledBg, ledStroke, ledText;
    public final int highlightBg, highlightStroke;
    public final int swatchTop, swatchBot;
    public final int wHijri, wNext, wCountdown, wTimes, wClock;
    // 1.44: نص «المتبقي» في الودجت أكثر شفافية (ألفا D9)
    // وموضوع في مستطيل شفاف بحواف صغيرة جدًا

    private Themes(int[] c){
        outer=c[0]; boardTop=c[1]; boardMid=c[2]; boardBot=c[3]; boardStroke=c[4];
        ink=c[5]; accent=c[6]; muted=c[7];
        ledBg=c[8]; ledStroke=c[9]; ledText=c[10];
        highlightBg=c[11]; highlightStroke=c[12];
        swatchTop=c[13]; swatchBot=c[14];
        wHijri=c[15]; wNext=c[16]; wCountdown=c[17]; wTimes=c[18]; wClock=c[19];
    }

    private static final Themes[] ALL={
        // الصحراوي: اللوحة الكريمية المذهّبة الحالية كما هي
        new Themes(new int[]{
            0xFF1D1208,0xFFFBF3DE,0xFFF3E2BC,0xFFE8CFA0,0xFFC9A227,
            0xFF4A2E14,0xFF8A5A2B,0xFF7A4A16,
            0xFF140B06,0xFF5C3A10,0xFFFF2A2A,
            0xFFFFE9A8,0xFFC9A227,
            0xFF3A2C50,0xFFC98A3D,
            0xFFE9C766,0xFFFFFFFF,0xD9FFD9A0,0xFFF3E5C3,0xFFFF2A2A}),
        // التراثي: كريمي وأخضر مزرقّ كحُلّة الكتاب
        new Themes(new int[]{
            0xFF0A3F3E,0xFFFDF8EC,0xFFF7EFDA,0xFFEDDFC2,0xFF0F5E5C,
            0xFF2B2118,0xFF0F5E5C,0xFF6B5A44,
            0xFF062B2A,0xFF0F5E5C,0xFFFF2A2A,
            0xFFD7ECEA,0xFF0F5E5C,
            0xFF0F5E5C,0xFF0F5E5C,
            0xFFE9C766,0xFFFFFFFF,0xD9CFE8E4,0xFFFDF8EC,0xFFFF2A2A}),
        // الليلي: داكن وذهبي
        new Themes(new int[]{
            0xFF05070D,0xFF232A45,0xFF141A2E,0xFF10131C,0xFFE9C766,
            0xFFE8E4D8,0xFFE9C766,0xFF9AA3B8,
            0xFF05070D,0xFF3A4468,0xFFFF2A2A,
            0xFF2C3554,0xFFE9C766,
            0xFF10131C,0xFF10131C,
            0xFFE9C766,0xFFFFFFFF,0xD9C9D2E8,0xFFE8E4D8,0xFFFF2A2A}),
        // العصري: أبيض وأزرق
        new Themes(new int[]{
            0xFFDCE7F5,0xFFFFFFFF,0xFFF4F8FE,0xFFEEF2F8,0xFF1458D4,
            0xFF17202B,0xFF1458D4,0xFF7A8699,
            0xFF0B1E3D,0xFF1458D4,0xFFFF2A2A,
            0xFFDCEAFC,0xFF1458D4,
            0xFF1458D4,0xFF1458D4,
            0xFFBFD8FA,0xFFFFFFFF,0xD9DCEAFC,0xFFFFFFFF,0xFFFF2A2A}),
    };

    public static int clamp(int i){ return i<0||i>=COUNT?DESERT:i; }
    public static Themes of(int i){ return ALL[clamp(i)]; }

    // لون ساعة الودجت يتناوب كل ربع ساعة: لون صورة Hilal الأوسط D0B09A ثم أصفر كريمي ثم أزرق فاتح ثم يعود (1.51: لون الصورة الأوسط بديلًا عن الخوخي الفاتح)
    public static final int CLOCK_PICTURE_MIDDLE=0xFFD0B09A;
    public static final int CLOCK_CREAM_YELLOW=0xFFDCC791;
    public static final int CLOCK_LIGHT_BLUE=0xFFADD8E6;
    // 1.53: علامة عدّاد الودجت وحدها أبيض شفاف (ألفا 99،
    // أي ٦٠٪ عتمة): «ص»/«م» بالعربية وAM/PM بالإنجليزية،
    // بحجمها الحالي ولون العدّاد المتناوب كما هو
    public static final int CLOCK_MARKER_WHITE_TRANSPARENT=0x99FFFFFF;
    private static final int[] CLOCK_COLORS={CLOCK_PICTURE_MIDDLE,CLOCK_CREAM_YELLOW,CLOCK_LIGHT_BLUE};

    /** حرف الصباح/المساء يمين توقيت ساعة الودجت: «ص» قبل الظهر و«م» بعده. */
    public static String amPmMarker(int hourOfDay){
        int h=((hourOfDay%24)+24)%24;
        return h<12?"ص":"م";
    }

    /** لون الساعة عند دقيقة من اليوم (٠–١٤٣٩): يتبدل عند كل حد ربع ساعة. */
    public static int clockColorAtMinuteOfDay(int minuteOfDay){
        int m=((minuteOfDay%1440)+1440)%1440;
        return CLOCK_COLORS[(m/15)%CLOCK_COLORS.length];
    }
}
