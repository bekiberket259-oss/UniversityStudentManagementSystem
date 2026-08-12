package com.university.util;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Internationalisation utilities with caching, argument formatting, and request‑aware locale.
 */
public class LocaleUtil {

    private static final Logger logger = LoggerFactory.getLogger(LocaleUtil.class);
    private static final String BUNDLE_NAME = "i18n.messages";
    private static final ConcurrentHashMap<Locale, ResourceBundle> BUNDLE_CACHE = new ConcurrentHashMap<>();

    private LocaleUtil() {}

    /**
     * Returns the localized message for the given key and locale.
     * Falls back to the system default locale, then to English, and finally to the key itself.
     */
    public static String getMessage(String key, Locale locale) {
        ResourceBundle bundle = getBundle(locale);
        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            logger.warn("Key '{}' not found for locale '{}'", key, locale);
            // try English fallback
            try {
                ResourceBundle enBundle = getBundle(Locale.ENGLISH);
                return enBundle.getString(key);
            } catch (MissingResourceException ex) {
                return "??" + key + "??";
            }
        }
    }

    /**
     * Returns a formatted message, replacing {0}, {1}, … with the given arguments.
     */
    public static String getMessage(String key, Locale locale, Object... args) {
        String pattern = getMessage(key, locale);
        try {
            return MessageFormat.format(pattern, args);
        } catch (IllegalArgumentException e) {
            logger.warn("Error formatting message '{}'", key, e);
            return pattern;
        }
    }

    /**
     * Convenience method that extracts the locale from the request (Accept-Language header).
     */
    public static String getMessage(HttpServletRequest request, String key, Object... args) {
        Locale locale = request.getLocale();
        if (locale == null) {
            locale = Locale.getDefault();
        }
        return getMessage(key, locale, args);
    }

    /** Clears the bundle cache (call after hot‑reloading resource bundles). */
    public static void clearCache() {
        BUNDLE_CACHE.clear();
        logger.info("Locale bundle cache cleared");
    }

    private static ResourceBundle getBundle(Locale locale) {
        return BUNDLE_CACHE.computeIfAbsent(locale, loc -> {
            try {
                return ResourceBundle.getBundle(BUNDLE_NAME, loc,
                        Thread.currentThread().getContextClassLoader());
            } catch (MissingResourceException e) {
                // If even the default bundle is missing, create an empty bundle
                logger.error("Resource bundle '{}' not found for locale '{}'", BUNDLE_NAME, loc);
                return new EmptyResourceBundle();
            }
        });
    }

    /**
     * Fallback bundle that returns a placeholder for every key.
     */
    private static class EmptyResourceBundle extends ResourceBundle {
        @Override
        protected Object handleGetObject(String key) {
            return "??" + key + "??";
        }

        @Override
        public java.util.Enumeration<String> getKeys() {
            return java.util.Collections.emptyEnumeration();
        }
    }
}