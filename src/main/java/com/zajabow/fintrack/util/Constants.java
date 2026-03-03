package com.zajabow.fintrack.util;

public class Constants {

    // Application constants
    public static final String APP_NAME = "FinTrack";
    public static final String APP_VERSION = "1.0.0";
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;

    // Security constants
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String AUTH_HEADER = "Authorization";
    public static final long JWT_EXPIRATION_MS = 86400000; // 24 hours
    public static final long REFRESH_TOKEN_EXPIRATION_MS = 604800000; // 7 days

    // Financial constants
    public static final String DEFAULT_CURRENCY = "USD";
    public static final int DEFAULT_DECIMAL_PLACES = 2;
    public static final int BUDGET_ALERT_THRESHOLD = 80; // percentage
    public static final int MAX_TRANSACTION_AMOUNT = 1000000000; // 1 billion

    // Date/Time constants
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static final String TIME_ZONE = "UTC";

    // Validation constants
    public static final int MAX_EMAIL_LENGTH = 255;
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 500;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 100;

    // File constants
    public static final long MAX_FILE_SIZE = 10485760; // 10MB
    public static final String[] ALLOWED_FILE_TYPES = {
            "image/jpeg", "image/png", "image/gif", "application/pdf"
    };

    // API constants
    public static final String API_VERSION = "/api/v1";
    public static final int RATE_LIMIT_REQUESTS = 100;
    public static final int RATE_LIMIT_TIME_WINDOW = 3600; // 1 hour in seconds

    // Error messages
    public static final String ERROR_INVALID_CREDENTIALS = "Invalid email or password";
    public static final String ERROR_USER_NOT_FOUND = "User not found";
    public static final String ERROR_EMAIL_EXISTS = "Email already exists";
    public static final String ERROR_INSUFFICIENT_FUNDS = "Insufficient funds";
    public static final String ERROR_UNAUTHORIZED_ACCESS = "Unauthorized access";

    // Success messages
    public static final String SUCCESS_USER_REGISTERED = "User registered successfully";
    public static final String SUCCESS_LOGIN = "Login successful";
    public static final String SUCCESS_LOGOUT = "Logout successful";
    public static final String SUCCESS_TRANSACTION_CREATED = "Transaction created successfully";
}