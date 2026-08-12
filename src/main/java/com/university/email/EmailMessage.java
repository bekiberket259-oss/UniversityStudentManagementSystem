package com.university.email;

/**
 * Holds all the data needed to send an email.
 */
public class EmailMessage {

    private String recipient;
    private String subject;
    private String htmlBody;
    private EmailPriority priority = EmailPriority.NORMAL;

    public EmailMessage() {}

    public EmailMessage(String recipient, String subject, String htmlBody) {
        this.recipient = recipient;
        this.subject = subject;
        this.htmlBody = htmlBody;
    }

    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getHtmlBody() { return htmlBody; }
    public void setHtmlBody(String htmlBody) { this.htmlBody = htmlBody; }

    public EmailPriority getPriority() { return priority; }
    public void setPriority(EmailPriority priority) { this.priority = priority; }
}