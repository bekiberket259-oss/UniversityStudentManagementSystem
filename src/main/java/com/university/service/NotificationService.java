package com.university.service;

import com.university.model.Notification;
import java.util.Map;
import java.util.Set;

public interface NotificationService {
    /**
     * Returns a Map with keys:
     * "notifications" -> List<Notification>
     * "totalPages" -> int
     * "unreadCount" -> long
     */
    Map<String, Object> getInbox(Long userId, int page, String filter);

    /** Marks a notification as read (only if it belongs to the user). */
    void markAsRead(Long notificationId, Long userId) throws SecurityException;

    /** Marks all unread notifications for the user as read. */
    void markAllAsRead(Long userId);

    /** Soft‑deletes a notification (only if it belongs to the user). */
    void deleteNotification(Long notificationId, Long userId) throws SecurityException;

    /** Returns a notification if it belongs to the user. */
    Notification getNotification(Long notificationId, Long userId) throws SecurityException;
/**
 * Sends a notification to multiple recipients.
 * @param recipientIds set of validated user IDs
 * @param title        notification title
 * @param message      full message text
 * @param senderUserId the ID of the user performing the send
 * @throws IllegalArgumentException if any recipient does not exist or other rule is violated
 */
void sendBulkNotification(Set<Long> recipientIds, String title, String message, Long senderUserId)
        throws Exception;



}