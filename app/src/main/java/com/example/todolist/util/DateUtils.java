package com.example.todolist.util;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Locale;

/**
 * 日期工具：截止日期按本地日期字符串存储，完成时间按毫秒时间戳存储。
 */
public final class DateUtils {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault());
    private static final String[] WEEKDAYS = {"一", "二", "三", "四", "五", "六", "日"};

    private DateUtils() {
    }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDate toLocalDate(Long millis) {
        if (millis == null) {
            return null;
        }
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static String formatTime(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
                .toLocalTime().format(TIME_FORMAT);
    }

    public static LocalDate weekStart(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDate monthStart(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    public static String dueDateLabel(String dueDate, LocalDate today) {
        if (dueDate == null || dueDate.isEmpty()) {
            return "";
        }
        try {
            LocalDate date = LocalDate.parse(dueDate);
            if (date.equals(today)) {
                return "今天截止";
            }
            if (date.equals(today.plusDays(1))) {
                return "明天截止";
            }
            if (date.equals(today.minusDays(1))) {
                return "昨天截止";
            }
            return "截止 " + dueDate;
        } catch (RuntimeException e) {
            return "截止 " + dueDate;
        }
    }

    public static String weekdayLabel(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "今";
        }
        return WEEKDAYS[date.getDayOfWeek().getValue() - 1];
    }

    public static String dateHeader(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "今天";
        }
        if (date.equals(today.minusDays(1))) {
            return "昨天";
        }
        return date.getYear() + "年" + date.getMonthValue() + "月" + date.getDayOfMonth() + "日";
    }

    /** MaterialDatePicker 使用 UTC 零点时间戳。 */
    public static long toUtcMillis(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static LocalDate fromUtcMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }
}
