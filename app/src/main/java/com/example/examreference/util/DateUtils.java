package com.example.examreference.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * 日期工具：全部使用 SimpleDateFormat / Calendar，而不是 java.time。
 *
 * <p>为什么不用 java.time？
 * minSdk = 24，而 java.time（LocalDate 等）是 API 26 才有的；
 * 在 API 24/25 的设备上会崩溃（除非开启 core library desugaring）。
 * 考试时最稳妥的写法就是 SimpleDateFormat + Calendar。
 *
 * <p>知识点：
 * <ul>
 *   <li>SimpleDateFormat 不是线程安全的，所以每次都 new 一个，不要做成 static 字段；</li>
 *   <li>数据库里的日期键统一用 "yyyy-MM-dd"，字符串可直接按字典序排序；</li>
 *   <li>展示时转成 "MM/dd"，更短，适合图表横轴。</li>
 * </ul>
 */
public final class DateUtils {

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "MM/dd";

    private DateUtils() {
        // 工具类
    }

    /** 今天的日期键，例如 "2026-11-28"。 */
    public static String todayKey() {
        return format(new Date(), DATE_PATTERN);
    }

    /** 指定日期键，例如 keyFor(date)。 */
    public static String keyFor(Date date) {
        return format(date, DATE_PATTERN);
    }

    /** 几天前的日期键：daysAgo = 0 表示今天。 */
    public static String keyForDaysAgo(int daysAgo) {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return format(calendar.getTime(), DATE_PATTERN);
    }

    /** 数据库键 "2026-11-28" → 图表横轴 "11/28"；解析失败就原样返回。 */
    public static String displayMonthDay(String dateKey) {
        try {
            Date date = new SimpleDateFormat(DATE_PATTERN, Locale.US).parse(dateKey);
            return date == null ? dateKey : format(date, DISPLAY_PATTERN);
        } catch (ParseException e) {
            return dateKey;
        }
    }

    private static String format(Date date, String pattern) {
        // 每次 new：SimpleDateFormat 非线程安全，共享实例会偶发解析错误
        return new SimpleDateFormat(pattern, Locale.US).format(date);
    }
}
