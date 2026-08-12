package com.university.email;

import com.university.util.ConfigReader;
import java.util.Properties;

/**
 * Central place to retrieve email configuration loaded from email.properties.
 */
public class EmailConfiguration {

    private final Properties props;

    public EmailConfiguration() {
        this.props = ConfigReader.loadProperties("email.properties");
    }

    public String getSmtpHost() {
        return props.getProperty("mail.smtp.host");
    }

    public int getSmtpPort() {
        return Integer.parseInt(props.getProperty("mail.smtp.port", "587"));
    }

    public boolean isSmtpAuth() {
        return Boolean.parseBoolean(props.getProperty("mail.smtp.auth", "true"));
    }

    public boolean isStartTlsEnable() {
        return Boolean.parseBoolean(props.getProperty("mail.smtp.starttls.enable", "true"));
    }

    public String getSslTrust() {
        return props.getProperty("mail.smtp.ssl.trust");
    }

    public String getUsername() {
        return props.getProperty("mail.username");
    }

    public String getPassword() {
        return props.getProperty("mail.password");
    }

    public String getDefaultFrom() {
        return props.getProperty("mail.default.from");
    }

    public String getTemplatesPath() {
        return props.getProperty("mail.templates.path", "/templates/email/");
    }

    public int getMaxRetries() {
        return Integer.parseInt(props.getProperty("mail.max.retries", "3"));
    }

    public int getQueueCapacity() {
        return Integer.parseInt(props.getProperty("mail.queue.capacity", "1000"));
    }
}