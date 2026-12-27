package com.babywords.record;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class Dates {

    private static final SimpleDateFormat DB = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private static final SimpleDateFormat CN = new SimpleDateFormat("yyyy年M月d日 EEEE", Locale.CHINA);

    private Dates() {
    }

    public static String today() {
        return DB.format(new Date());
    }

    public static String monthPrefix() {
        return new SimpleDateFormat("yyyy-MM", Locale.US).format(new Date());
    }

    public static String shift(String date, int days) {
        try {
            Calendar c = Calendar.getInstance();
            c.setTime(DB.parse(date));
            c.add(Calendar.DAY_OF_MONTH, days);
            return DB.format(c.getTime());
        } catch (ParseException e) {
            return date;
        }
    }

    public static String shiftMonth(String date, int months) {
        try {
            Calendar c = Calendar.getInstance();
            c.setTime(DB.parse(date));
            int day = c.get(Calendar.DAY_OF_MONTH);
            c.set(Calendar.DAY_OF_MONTH, 1);
            c.add(Calendar.MONTH, months);
            int max = c.getActualMaximum(Calendar.DAY_OF_MONTH);
            c.set(Calendar.DAY_OF_MONTH, Math.min(day, max));
            return DB.format(c.getTime());
        } catch (ParseException e) {
            return date;
        }
    }

    public static String formatCn(String date) {
        try {
            return CN.format(DB.parse(date));
        } catch (ParseException e) {
            return date;
        }
    }

    public static String monthTitle(int year, int month) {
        return year + "年" + (month + 1) + "月";
    }

    public static int daysInMonth(int year, int month) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, 1);
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /** 周日=0, 周一=1 ... 周六=6 */
    public static int firstWeekday(int year, int month) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, 1);
        return c.get(Calendar.DAY_OF_WEEK) - 1;
    }

    public static int[] ymd(String date) {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(DB.parse(date));
        } catch (ParseException ignored) {
        }
        return new int[]{c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)};
    }

    public static String fromYmd(int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(year, month, day, 12, 0, 0);
        return DB.format(c.getTime());
    }

    /** 返回日期对应的天数序号(UTC 天,不受夏令时影响),用于按真实时间跨度绘制图表 */
    public static long dayNumber(String date) {
        int[] v = ymd(date);
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.clear();
        c.set(v[0], v[1], v[2]);
        return c.getTimeInMillis() / 86400000L;
    }

    /** 简短日期标签,如 11/20,适用于图表横轴 */
    public static String shortMd(String date) {
        int[] v = ymd(date);
        return (v[1] + 1) + "/" + v[2];
    }

    public static String shortDate(String date) {
        try {
            Calendar c = Calendar.getInstance();
            c.setTime(DB.parse(date));
            int m = c.get(Calendar.MONTH) + 1;
            int d = c.get(Calendar.DAY_OF_MONTH);
            if (c.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR)) {
                return m + "月" + d + "日";
            }
            return c.get(Calendar.YEAR) + "年" + m + "月" + d + "日";
        } catch (ParseException e) {
            return date;
        }
    }
}
