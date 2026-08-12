package com.university.dao;

import java.util.Map;

/**
 * Data access for system‑wide settings stored as key‑value pairs.
 */
public interface SystemSettingsDAO {

    /** Returns all settings as a key‑value map. */
    Map<String, String> getAllSettings();

    /** Updates or inserts a single setting. */
    void setSetting(String key, String value);

    /** Replaces all settings (used when restoring defaults). */
    void replaceAllSettings(Map<String, String> settings);
}