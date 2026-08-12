package com.university.async;

import com.university.email.EmailMessage;
import com.university.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A background task that sends an email via the injected EmailService.
 */
public class EmailTask implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(EmailTask.class);

    private final String recipient;
    private final String subject;
    private final String body;           // HTML content
    private final EmailService emailService;

    /**
     * @param emailService the shared email service (injected)
     * @param recipient    email address
     * @param subject      subject line
     * @param body         HTML email body
     */
    public EmailTask(EmailService emailService, String recipient, String subject, String body) {
        this.emailService = emailService;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
    }

    @Override
    public void run() {
        try {
            logger.info("Sending email asynchronously to: {}", recipient);
            // Use the service's own async method (or send directly if preferred)
            emailService.sendAsync(new EmailMessage(recipient, subject, body));
            logger.info("Email task completed for: {}", recipient);
        } catch (Exception e) {
            logger.error("Failed to send email to {}", recipient, e);
        }
    }
}