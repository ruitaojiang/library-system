package com.library.common;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * 日期工具。
 * 系统内部统一使用 "yyyy-MM-dd" 字符串存储日期（便于直接落盘与展示），
 * 需要做天数计算时再转换成 {@link LocalDate}。
 */
public final class Dates {

    /** 日期格式：2026-12-17 */
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** 时间格式：2026-12-17 09:30:00 */
    public static final DateTimeFormatter DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Dates() {
    }

    public static String today() {
        return LocalDate.now().format(DATE);
    }

    public static String now() {
        return LocalDateTime.now().format(DATETIME);
    }

    /** 解析日期字符串，非法或空返回 null（调用方自行处理）。 */
    public static LocalDate parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 计算两个日期相差的天数（to - from）。 */
    public static long daysBetween(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(from, to);
    }
}
