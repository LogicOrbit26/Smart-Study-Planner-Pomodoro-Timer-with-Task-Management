package com.smartstudyplanner.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Date, time, and duration formatting and parsing utilities.
 */
public final class DateTimeUtils {

    public static final DateTimeFormatter ISO_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy");
    public static final DateTimeFormatter DISPLAY_DATETIME_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    public static final DateTimeFormatter TIME_ONLY_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss");

    private DateTimeUtils() {
    }

    public static LocalDate parseIsoDate(String dateText) {
        if (dateText == null || dateText.isBlank()) {
            throw new IllegalArgumentException("Due date cannot be empty.");
        }
        try {
            return LocalDate.parse(dateText.trim(), ISO_DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-12-15).");
        }
    }

    public static String formatIsoDate(LocalDate date) {
        return date == null ? "" : date.format(ISO_DATE_FORMAT);
    }

    public static String formatDisplayDate(LocalDate date) {
        return date == null ? "No Date" : date.format(DISPLAY_DATE_FORMAT);
    }

    public static String formatDisplayDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DISPLAY_DATETIME_FORMAT);
    }

    public static String formatTimeOnly(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(TIME_ONLY_FORMAT);
    }

    public static String formatCountdown(long totalSeconds) {
        long clamped = Math.max(0, totalSeconds);
        long minutes = clamped / 60;
        long seconds = clamped % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    public static String formatDurationHuman(long totalSeconds) {
        long clamped = Math.max(0, totalSeconds);
        long hours = clamped / 3600;
        long minutes = (clamped % 3600) / 60;
        long seconds = clamped % 60;
        if (hours > 0) {
            return String.format("%dh %dm", hours, minutes);
        }
        if (minutes > 0) {
            return seconds > 0 ? String.format("%dm %ds", minutes, seconds) : String.format("%dm", minutes);
        }
        return String.format("%ds", seconds);
    }

    public static String formatHours(double hours) {
        return String.format("%.1f hrs", Math.max(0.0, hours));
    }

    public static boolean isToday(LocalDate date) {
        return date != null && date.equals(LocalDate.now());
    }
}
