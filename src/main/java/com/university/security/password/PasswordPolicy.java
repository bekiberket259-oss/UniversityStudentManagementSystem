package com.university.security.password;

import com.university.util.ConfigReader;

import java.util.Properties;

/**
 * Immutable password policy loaded from security.properties.
 * Includes BCrypt cost factor.
 */
public class PasswordPolicy {

    private final int minLength;
    private final boolean requireUppercase;
    private final boolean requireLowercase;
    private final boolean requireDigit;
    private final boolean requireSpecial;
    private final int historySize;
    private final int maxAgeDays;
    private final int bcryptCost;

    public PasswordPolicy() {
        Properties props = ConfigReader.loadProperties("security.properties");
        this.minLength = Integer.parseInt(
                ConfigReader.getProperty(props, "password.min.length", "12"));
        this.requireUppercase = Boolean.parseBoolean(
                ConfigReader.getProperty(props, "password.require.uppercase", "true"));
        this.requireLowercase = Boolean.parseBoolean(
                ConfigReader.getProperty(props, "password.require.lowercase", "true"));
        this.requireDigit = Boolean.parseBoolean(
                ConfigReader.getProperty(props, "password.require.digit", "true"));
        this.requireSpecial = Boolean.parseBoolean(
                ConfigReader.getProperty(props, "password.require.special", "true"));
        this.historySize = Integer.parseInt(
                ConfigReader.getProperty(props, "password.history.size", "5"));
        this.maxAgeDays = Integer.parseInt(
                ConfigReader.getProperty(props, "password.max.age.days", "90"));
        this.bcryptCost = Integer.parseInt(
                ConfigReader.getProperty(props, "security.bcrypt.cost", "12"));
    }

    public int getMinLength() { return minLength; }
    public boolean isRequireUppercase() { return requireUppercase; }
    public boolean isRequireLowercase() { return requireLowercase; }
    public boolean isRequireDigit() { return requireDigit; }
    public boolean isRequireSpecial() { return requireSpecial; }
    public int getHistorySize() { return historySize; }
    public int getMaxAgeDays() { return maxAgeDays; }
    public int getBcryptCost() { return bcryptCost; }
}