package com.softtechnology.hms.utils;

import com.softtechnology.hms.config.AppConfig;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private static final DateTimeFormatter DB_DATE_FMT = DateTimeFormatter.ofPattern(AppConfig.DATE_FORMAT);
    private static final DateTimeFormatter DB_DATETIME_FMT = DateTimeFormatter.ofPattern(AppConfig.DATETIME_FORMAT);
    private static final DateTimeFormatter DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern(AppConfig.DISPLAY_DATE_FORMAT);
    private static final DateTimeFormatter DISPLAY_DATETIME_FMT = DateTimeFormatter.ofPattern(AppConfig.DISPLAY_DATETIME_FORMAT);

    private DateUtils() {}

    public static String today() {
        return LocalDate.now().format(DB_DATE_FMT);
    }

    public static String nowDatetime() {
        return LocalDateTime.now().format(DB_DATETIME_FMT);
    }

    public static String toDisplayDate(String dbDate) {
        if (dbDate == null || dbDate.isBlank()) return "";
        try {
            return LocalDate.parse(dbDate, DB_DATE_FMT).format(DISPLAY_DATE_FMT);
        } catch (Exception e) {
            return dbDate;
        }
    }

    public static String toDisplayDatetime(String dbDatetime) {
        if (dbDatetime == null || dbDatetime.isBlank()) return "";
        try {
            return LocalDateTime.parse(dbDatetime, DB_DATETIME_FMT).format(DISPLAY_DATETIME_FMT);
        } catch (Exception e) {
            return dbDatetime;
        }
    }

    public static LocalDate parseDate(String dbDate) {
        if (dbDate == null || dbDate.isBlank()) return null;
        return LocalDate.parse(dbDate, DB_DATE_FMT);
    }

    public static String fromLocalDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DB_DATE_FMT);
    }

    public static long daysBetween(String checkIn, String checkOut) {
        try {
            LocalDate in = LocalDate.parse(checkIn, DB_DATE_FMT);
            LocalDate out = LocalDate.parse(checkOut, DB_DATE_FMT);
            return ChronoUnit.DAYS.between(in, out);
        } catch (Exception e) {
            return 0;
        }
    }

    public static boolean isDateRangeOverlapping(String start1, String end1, String start2, String end2) {
        try {
            LocalDate s1 = LocalDate.parse(start1, DB_DATE_FMT);
            LocalDate e1 = LocalDate.parse(end1, DB_DATE_FMT);
            LocalDate s2 = LocalDate.parse(start2, DB_DATE_FMT);
            LocalDate e2 = LocalDate.parse(end2, DB_DATE_FMT);
            return s1.isBefore(e2) && e1.isAfter(s2);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isValidDateRange(String checkIn, String checkOut) {
        try {
            LocalDate in = LocalDate.parse(checkIn, DB_DATE_FMT);
            LocalDate out = LocalDate.parse(checkOut, DB_DATE_FMT);
            return out.isAfter(in);
        } catch (Exception e) {
            return false;
        }
    }

    public static String daysAgo(int days) {
        return LocalDate.now().minusDays(days).format(DB_DATE_FMT);
    }

    public static String startOfYear() {
        return LocalDate.now().withDayOfYear(1).format(DB_DATE_FMT);
    }

    public static String currentMonth() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    public static String currentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }
}
