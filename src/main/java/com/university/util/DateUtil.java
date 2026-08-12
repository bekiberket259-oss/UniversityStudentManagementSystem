package com.university.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Robust date and time conversion utilities.
 */
public class DateUtil {

    private static final Logger logger = LoggerFactory.getLogger(DateUtil.class);

    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter ISO_DATETIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    // Commonly used formats
    private static final DateTimeFormatter[] COMMON_DATE_FORMATS = {
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("M/d/yyyy"),
            DateTimeFormatter.ofPattern("d/M/yyyy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yyyy")
    };

    private DateUtil() {}

    /**
     * Tries to parse a date string using a flexible set of patterns.
     * @return {@link Optional} containing the parsed date, or empty if unparseable.
     */
    public static Optional<LocalDate> parseDate(String value) {
        if (value == null || value.isBlank()) return Optional.empty();
        for (DateTimeFormatter fmt : COMMON_DATE_FORMATS) {
            try {
                return Optional.of(LocalDate.parse(value.trim(), fmt));
            } catch (DateTimeParseException ignored) {}
        }
        logger.debug("Could not parse date: {}", value);
        return Optional.empty();
    }

    /** Same as parseDate but with explicit formatters. */
    public static Optional<LocalDate> parseDate(String value, DateTimeFormatter... formatters) {
        if (value == null || value.isBlank()) return Optional.empty();
        for (DateTimeFormatter fmt : formatters) {
            try { return Optional.of(LocalDate.parse(value.trim(), fmt)); }
            catch (DateTimeParseException ignored) {}
        }
        return Optional.empty();
    }

    public static Optional<LocalDateTime> parseDateTime(String value) {
        if (value == null || value.isBlank()) return Optional.empty();
        try { return Optional.of(LocalDateTime.parse(value.trim(), ISO_DATETIME)); }
        catch (DateTimeParseException e) { return Optional.empty(); }
    }

    public static String format(LocalDate date) { return date != null ? date.format(ISO_DATE) : ""; }
    public static String format(LocalDateTime dt) { return dt != null ? dt.format(ISO_DATETIME) : ""; }

    // Conversion helpers
    public static java.sql.Date toSqlDate(LocalDate date) {
        return date != null ? java.sql.Date.valueOf(date) : null;
    }

    public static LocalDate fromSqlDate(java.sql.Date date) {
        return date != null ? date.toLocalDate() : null;
    }

    public static java.sql.Timestamp toTimestamp(LocalDateTime dt) {
        return dt != null ? java.sql.Timestamp.valueOf(dt) : null;
    }

    public static LocalDateTime fromTimestamp(java.sql.Timestamp ts) {
        return ts != null ? ts.toLocalDateTime() : null;
    }
}