package com.university.dao;

import com.university.model.Notification;
import java.util.List;

public interface NotificationDAO {
    List<Notification> findByUser(Long userId, String filter, int page, int pageSize);
    long countByUser(Long userId, String filter);

    Notification findById(Long id);   // returns single notification or null

    boolean markAsRead(Long notificationId, Long userId);
    boolean markAllAsRead(Long userId);
    boolean softDelete(Long notificationId, Long userId);
    long countUnread(Long userId);
    void bulkInsert(List<Notification> notifications);
}