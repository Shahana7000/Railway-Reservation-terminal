package com.shahana.railway.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public final class DateUtil {

    // Replace 'y' with 'u' so ResolverStyle.STRICT works without an era field
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern(RailwayConstants.DATE_PATTERN.replace('y', 'u'))
            .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter
            .ofPattern(RailwayConstants.TIME_PATTERN)
            .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter
            .ofPattern(RailwayConstants.DATE_TIME_PATTERN.replace('y', 'u'))
            .withResolverStyle(ResolverStyle.STRICT);

    private DateUtil() {
        // Prevent instantiation
    }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }

    public static LocalDate parseDate(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new DateTimeParseException("Date cannot be blank.", "", 0);
        }
        return LocalDate.parse(text.trim(), DATE_FORMATTER);
    }

    public static LocalTime parseTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new DateTimeParseException("Time cannot be blank.", "", 0);
        }
        return LocalTime.parse(text.trim(), TIME_FORMATTER);
    }

    public static LocalDateTime parseDateTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new DateTimeParseException("Date-time cannot be blank.", "", 0);
        }
        return LocalDateTime.parse(text.trim(), DATE_TIME_FORMATTER);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMATTER);
    }

    public static String formatTime(LocalTime time) {
        return time == null ? "" : time.format(TIME_FORMATTER);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME_FORMATTER);
    }

    public static boolean isValidDate(String text) {
        try {
            parseDate(text);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    public static boolean isValidTime(String text) {
        try {
            parseTime(text);
            return true;
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    public static boolean isToday(LocalDate date) {
        return date != null && date.equals(today());
    }

    public static boolean isToday(LocalDateTime dateTime) {
        return dateTime != null && dateTime.toLocalDate().equals(today());
    }

    public static boolean isFutureOrToday(LocalDate date) {
        return date != null && !date.isBefore(today());
    }

    public static boolean isWithinBookingWindow(LocalDate journeyDate) {
        if (journeyDate == null) {
            return false;
        }
        LocalDate current = today();
        LocalDate maxDate = current.plusDays(RailwayConstants.MAX_ADVANCE_BOOKING_DAYS);
        return !journeyDate.isBefore(current) && !journeyDate.isAfter(maxDate);
    }
}
