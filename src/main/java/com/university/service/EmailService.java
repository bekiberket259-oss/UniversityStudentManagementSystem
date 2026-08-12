package com.university.service;

import com.university.email.EmailMessage;
import com.university.model.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * Business interface for sending all types of system emails.
 */
public interface EmailService {

    /**
     * Sends a welcome email after a new user account is created.
     */
    void sendWelcomeEmail(User user);

    /**
     * Sends a security notification after a successful login.
     */
    void sendLoginNotification(User user, HttpServletRequest request);

    /**
     * Sends a password reset email containing a secure, time‑limited link.
     */
    void sendPasswordResetEmail(User user, String resetToken);

    /**
     * Sends an account verification email (used during registration).
     */
    void sendVerificationEmail(User user, String verificationToken);

    /**
     * Confirms that a student has been enrolled in a course.
     */
    void sendEnrollmentConfirmation(Student student, Course course);

    /**
     * Notifies a student that a new grade has been posted.
     */
    void sendGradeNotification(Student student, Course course, Grade grade);

    /**
     * Sends a bulk announcement to a list of recipients.
     * @param recipients list of email addresses
     * @param subject    the subject line
     * @param htmlContent the HTML body of the announcement
     */
    void sendAnnouncement(List<String> recipients, String subject, String htmlContent);

    /**
     * Sends an email asynchronously (places it on a background queue).
     * @param message the email to be sent
     */
    void sendAsync(EmailMessage message);
}