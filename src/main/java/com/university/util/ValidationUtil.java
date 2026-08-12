package com.university.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Comprehensive validation utilities.
 */
public class ValidationUtil {

    private static final Logger logger = LoggerFactory.getLogger(ValidationUtil.class);

    // Improved email pattern (does not catch all edge cases, but much better)
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                            Pattern.CASE_INSENSITIVE);

    // Simple phone pattern (adjust as needed)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\-\\s]{7,15}$");

    private ValidationUtil() {}

    public static boolean isBlank(String str) { return str == null || str.isBlank(); }

    public static boolean isPositive(Long number) { return number != null && number > 0; }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /** Checks if the string is a non‑negative integer. */
    public static boolean isNonNegativeInteger(String value) {
        if (isBlank(value)) return false;
        try {
            int num = Integer.parseInt(value.trim());
            return num >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** Checks if the string is a valid positive integer. */
    public static boolean isPositiveInteger(String value) {
        if (isBlank(value)) return false;
        try {
            return Integer.parseInt(value.trim()) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isUUID(String value) {
        if (isBlank(value)) return false;
        try {
            java.util.UUID.fromString(value.trim());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    public static boolean isDate(String value) {
        if (isBlank(value)) return false;
        try {
            LocalDate.parse(value.trim(), DateUtil.ISO_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean isFutureDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }

    public static boolean isPastDate(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }
}