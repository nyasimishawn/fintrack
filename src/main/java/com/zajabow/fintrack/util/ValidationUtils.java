package com.zajabow.fintrack.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtils {

    // Regex patterns
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{6,}$");

    private static final Pattern CURRENCY_PATTERN =
            Pattern.compile("^[A-Z]{3}$");

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.length() > Constants.MAX_EMAIL_LENGTH) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate password strength
     */
    public static boolean isValidPassword(String password) {
        if (password == null ||
                password.length() < Constants.MIN_PASSWORD_LENGTH ||
                password.length() > Constants.MAX_PASSWORD_LENGTH) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Validate currency code (ISO 4217)
     */
    public static boolean isValidCurrency(String currency) {
        if (currency == null) return false;
        return CURRENCY_PATTERN.matcher(currency).matches();
    }

    /**
     * Validate amount is positive and within reasonable limits
     */
    public static boolean isValidAmount(BigDecimal amount) {
        if (amount == null) return false;
        return amount.compareTo(BigDecimal.ZERO) > 0 &&
                amount.compareTo(BigDecimal.valueOf(Constants.MAX_TRANSACTION_AMOUNT)) <= 0;
    }

    /**
     * Validate percentage (0-100)
     */
    public static boolean isValidPercentage(BigDecimal percentage) {
        if (percentage == null) return false;
        return percentage.compareTo(BigDecimal.ZERO) >= 0 &&
                percentage.compareTo(BigDecimal.valueOf(100)) <= 0;
    }

    /**
     * Validate name (letters, spaces, hyphens, apostrophes)
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty() || name.length() > Constants.MAX_NAME_LENGTH) {
            return false;
        }
        return name.matches("^[a-zA-Z\\s-'’.]+$");
    }

    /**
     * Validate description length
     */
    public static boolean isValidDescription(String description) {
        if (description == null) return true; // Description is optional
        return description.length() <= Constants.MAX_DESCRIPTION_LENGTH;
    }

    /**
     * Validate date range (start date before end date)
     */
    public static boolean isValidDateRange(java.time.LocalDate startDate, java.time.LocalDate endDate) {
        if (startDate == null || endDate == null) return false;
        return !startDate.isAfter(endDate);
    }

    /**
     * Sanitize input string (basic XSS protection)
     */
    public static String sanitizeInput(String input) {
        if (input == null) return null;
        return input.replaceAll("<", "&lt;")
                .replaceAll(">", "&gt;")
                .replaceAll("\"", "&quot;")
                .replaceAll("'", "&#x27;")
                .replaceAll("/", "&#x2F;")
                .trim();
    }

    /**
     * Check if string is not null and not empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validate file size
     */
    public static boolean isValidFileSize(long fileSize) {
        return fileSize > 0 && fileSize <= Constants.MAX_FILE_SIZE;
    }

    /**
     * Validate file type
     */
    public static boolean isValidFileType(String contentType) {
        if (contentType == null) return false;
        for (String allowedType : Constants.ALLOWED_FILE_TYPES) {
            if (allowedType.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Round BigDecimal to specified decimal places
     */
    public static BigDecimal roundAmount(BigDecimal amount) {
        if (amount == null) return BigDecimal.ZERO;
        return amount.setScale(Constants.DEFAULT_DECIMAL_PLACES, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Calculate percentage of a value
     */
    public static BigDecimal calculatePercentage(BigDecimal value, BigDecimal percentage) {
        if (value == null || percentage == null) return BigDecimal.ZERO;
        return value.multiply(percentage)
                .divide(BigDecimal.valueOf(100), Constants.DEFAULT_DECIMAL_PLACES, java.math.RoundingMode.HALF_UP);
    }
}