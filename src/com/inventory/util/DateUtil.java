package com.inventory.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Date formatting helpers used across the UI.
 */
public class DateUtil {
    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter INPUT = DateTimeFormatter.ISO_DATE;

    public static String display(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY);
    }

    public static String input(LocalDate date) {
        return date == null ? "" : date.format(INPUT);
    }

    public static LocalDate parse(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        return LocalDate.parse(text.trim(), INPUT);
    }
}
