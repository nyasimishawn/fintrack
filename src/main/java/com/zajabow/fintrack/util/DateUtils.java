package com.zajabow.fintrack.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

public class DateUtils {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(Constants.DATE_FORMAT);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(Constants.DATE_TIME_FORMAT);

    /**
     * Get current date in application standard format
     */
    public static String getCurrentDateFormatted() {
        return LocalDate.now().format(DATE_FORMATTER);
    }

    /**
     * Get current date-time in application standard format
     */
    public static String getCurrentDateTimeFormatted() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    /**
     * Format LocalDate to string
     */
    public static String formatDate(LocalDate date) {
        if (date == null) return null;
        return date.format(DATE_FORMATTER);
    }

    /**
     * Format LocalDateTime to string
     */
    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return null;
        return dateTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * Parse string to LocalDate
     */
    public static LocalDate parseDate(String dateString) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        return LocalDate.parse(dateString, DATE_FORMATTER);
    }

    /**
     * Get start of month for a given date
     */
    public static LocalDate getStartOfMonth(LocalDate date) {
        return date.withDayOfMonth(1);
    }

    /**
     * Get end of month for a given date
     */
    public static LocalDate getEndOfMonth(LocalDate date) {
        return date.with(TemporalAdjusters.lastDayOfMonth());
    }

    /**
     * Get start of current month
     */
    public static LocalDate getStartOfCurrentMonth() {
        return getStartOfMonth(LocalDate.now());
    }

    /**
     * Get end of current month
     */
    public static LocalDate getEndOfCurrentMonth() {
        return getEndOfMonth(LocalDate.now());
    }

    /**
     * Check if a date is within a range (inclusive)
     */
    public static boolean isDateInRange(LocalDate date, LocalDate startDate, LocalDate endDate) {
        if (date == null || startDate == null || endDate == null) return false;
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    /**
     * Calculate days between two dates
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) return 0;
        return Math.abs(java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate));
    }

    /**
     * Check if a date is in the past
     */
    public static boolean isPastDate(LocalDate date) {
        if (date == null) return false;
        return date.isBefore(LocalDate.now());
    }

    /**
     * Check if a date is in the future
     */
    public static boolean isFutureDate(LocalDate date) {
        if (date == null) return false;
        return date.isAfter(LocalDate.now());
    }

    /**
     * Get age in years from birth date
     */
    public static int calculateAge(LocalDate birthDate) {
        if (birthDate == null) return 0;
        return (int) java.time.temporal.ChronoUnit.YEARS.between(birthDate, LocalDate.now());
    }

    /**
     * Get fiscal year for a date (assuming fiscal year starts in April)
     */
    public static int getFiscalYear(LocalDate date) {
        if (date == null) date = LocalDate.now();
        int year = date.getYear();
        return date.getMonthValue() >= 4 ? year : year - 1;
    }
}