package com.university.email;

import com.university.service.EmailService;
import com.university.async.TaskExecutor;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Full implementation of {@link EmailService} using Jakarta Mail.
 * Supports both synchronous sending and asynchronous background sending.
 */
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final EmailConfiguration config;
    private final EmailTemplateEngine templateEngine;

    // Optional – for advanced queueing you could use a BlockingQueue,
    // but TaskExecutor + EmailTask already handles background work.

    public EmailServiceImpl() {
        this.config = new EmailConfiguration();
        this.templateEngine = new EmailTemplateEngine(config.getTemplatesPath());
    }

    // ---------- Business-level email methods ----------

    @Override
    public void sendWelcomeEmail(com.university.model.User user) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("user", user);
        vars.put("verificationLink", "https://university.edu/verify?token=" + generateToken(user));
        String body = templateEngine.process("welcome", vars);
        send(new EmailMessage(user.getEmail(), "Welcome to the University", body));
    }

    @Override
    public void sendLoginNotification(com.university.model.User user, jakarta.servlet.http.HttpServletRequest request) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("user", user);
        vars.put("loginTime", java.time.LocalDateTime.now().toString());
        vars.put("ipAddress", request.getRemoteAddr());
        vars.put("device", request.getHeader("User-Agent"));
        vars.put("browser", request.getHeader("User-Agent")); // simplified
        String body = templateEngine.process("login-notification", vars);
        send(new EmailMessage(user.getEmail(), "Account Login Notification", body));
    }

    @Override
    public void sendPasswordResetEmail(com.university.model.User user, String resetToken) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("user", user);
        vars.put("resetLink", "https://university.edu/resetPassword?token=" + resetToken);
        vars.put("expiry", "30 minutes");
        String body = templateEngine.process("password-reset", vars);
        send(new EmailMessage(user.getEmail(), "Password Reset Request", body));
    }

    @Override
    public void sendVerificationEmail(com.university.model.User user, String verificationToken) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("user", user);
        vars.put("verificationLink", "https://university.edu/verify?token=" + verificationToken);
        vars.put("expiry", "24 hours");
        String body = templateEngine.process("account-verification", vars);
        send(new EmailMessage(user.getEmail(), "Verify Your Email Address", body));
    }

    @Override
    public void sendEnrollmentConfirmation(com.university.model.Student student, com.university.model.Course course) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("studentName", student.getFullName());
        vars.put("courseTitle", course.getTitle());
        vars.put("instructor", "To be announced");   // you can enrich later
        vars.put("semester", "Current Term");
        vars.put("enrollmentDate", java.time.LocalDate.now().toString());
        String body = templateEngine.process("enrollment-confirmation", vars);
        send(new EmailMessage(student.getEmail(), "Enrollment Confirmation", body));
    }

    @Override
    public void sendGradeNotification(com.university.model.Student student, com.university.model.Course course, com.university.model.Grade grade) {
        Map<String, Object> vars = new HashMap<>();
        vars.put("studentName", student.getFullName());
        vars.put("courseTitle", course.getTitle());
        vars.put("grade", grade.getLetterGrade());
        vars.put("gpa", student.getGpa());
        String body = templateEngine.process("grade-notification", vars);
        send(new EmailMessage(student.getEmail(), "Grade Posted: " + course.getCode(), body));
    }

    @Override
    public void sendAnnouncement(List<String> recipients, String subject, String htmlContent) {
        for (String recipient : recipients) {
            send(new EmailMessage(recipient, subject, htmlContent));
        }
    }

    // ---------- Low-level sending logic ----------

    /**
     * Sends an email synchronously (or delegates to async if preferred).
     */
    private void send(EmailMessage msg) {
        try {
            MimeMessage mimeMessage = createMimeMessage(msg);
            Transport.send(mimeMessage);
            logEmailSuccess(msg);
        } catch (MessagingException e) {
            logEmailFailure(msg, e);
        }
    }

    @Override
    public void sendAsync(EmailMessage message) {
        // Offload to background thread via TaskExecutor.
        // If you want to use an internal queue, you could put it on a BlockingQueue consumed by a worker.
        TaskExecutor.submit(() -> send(message));
    }

    private MimeMessage createMimeMessage(EmailMessage msg) throws MessagingException {
        Properties mailProps = new Properties();
        mailProps.put("mail.smtp.host", config.getSmtpHost());
        mailProps.put("mail.smtp.port", String.valueOf(config.getSmtpPort()));
        mailProps.put("mail.smtp.auth", String.valueOf(config.isSmtpAuth()));
        mailProps.put("mail.smtp.starttls.enable", String.valueOf(config.isStartTlsEnable()));
        mailProps.put("mail.smtp.ssl.trust", config.getSslTrust());

        Session session = Session.getInstance(mailProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(config.getUsername(), config.getPassword());
            }
        });

        MimeMessage mimeMessage = new MimeMessage(session);
        mimeMessage.setFrom(new InternetAddress(config.getDefaultFrom()));
        mimeMessage.setRecipient(Message.RecipientType.TO, new InternetAddress(msg.getRecipient()));
        mimeMessage.setSubject(msg.getSubject());
        mimeMessage.setContent(msg.getHtmlBody(), "text/html; charset=utf-8");
        return mimeMessage;
    }

    private void logEmailSuccess(EmailMessage msg) {
        logger.info("Email sent successfully to {} [subject='{}']", msg.getRecipient(), msg.getSubject());
        // could insert into email_logs table via DAO
    }

    private void logEmailFailure(EmailMessage msg, Exception e) {
        logger.error("Failed to send email to {} [subject='{}']: {}", msg.getRecipient(), msg.getSubject(), e.getMessage());
        // could insert into email_logs table with status FAILED
    }

    // Placeholder token generation (in real code, use secure random + persistence)
    private String generateToken(com.university.model.User user) {
        return UUID.randomUUID().toString();
    }
}