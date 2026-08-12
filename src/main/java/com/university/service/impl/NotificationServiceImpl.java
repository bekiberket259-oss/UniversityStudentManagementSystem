package com.university.service.impl;

import com.university.dao.NotificationDAO;
import com.university.dao.UserDAO;
import com.university.dao.impl.NotificationDAOImpl;
import com.university.dao.impl.UserDAOImpl;
import com.university.model.Notification;
import com.university.service.NotificationService;

import java.util.*;

public class NotificationServiceImpl implements NotificationService {

    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;
    private static final int PAGE_SIZE = 20;

    public NotificationServiceImpl() {
        this.notificationDAO = new NotificationDAOImpl();
        this.userDAO = new UserDAOImpl();
    }

    public NotificationServiceImpl(NotificationDAO notificationDAO, UserDAO userDAO) {
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
    }

    @Override
    public Map<String, Object> getInbox(Long userId, int page, String filter) {
        if (filter == null || (!filter.equals("read") && !filter.equals("unread"))) {
            filter = "";
        }
        long total = notificationDAO.countByUser(userId, filter);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        if (page < 1) page = 1;
        if (page > totalPages && totalPages > 0) page = totalPages;

        List<Notification> notifications = notificationDAO.findByUser(userId, filter, page, PAGE_SIZE);
        long unreadCount = notificationDAO.countUnread(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("notifications", notifications);
        result.put("totalPages", totalPages);
        result.put("unreadCount", unreadCount);
        result.put("currentPage", page);
        return result;
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) throws SecurityException {
        Notification notif = notificationDAO.findById(notificationId);
        if (notif == null || !notif.getRecipientId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        notificationDAO.markAsRead(notificationId, userId);
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationDAO.markAllAsRead(userId);
    }

    @Override
    public void deleteNotification(Long notificationId, Long userId) throws SecurityException {
        Notification notif = notificationDAO.findById(notificationId);
        if (notif == null || !notif.getRecipientId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        notificationDAO.softDelete(notificationId, userId);
    }

    @Override
    public Notification getNotification(Long notificationId, Long userId) throws SecurityException {
        Notification notif = notificationDAO.findById(notificationId);
        if (notif == null || !notif.getRecipientId().equals(userId)) {
            throw new SecurityException("Access denied");
        }
        return notif;
    }

    @Override
    public void sendBulkNotification(Set<Long> recipientIds, String title, String message, Long senderUserId)
            throws Exception {
        // 1. Validate recipients
        for (Long recipientId : recipientIds) {
            if (!userDAO.existsById(recipientId)) {
                throw new IllegalArgumentException("User ID " + recipientId + " does not exist.");
            }
        }

        // 2. Build notification objects
        List<Notification> list = new ArrayList<>();
        for (Long recipientId : recipientIds) {
            Notification n = new Notification();
            n.setRecipientId(recipientId);
            n.setTitle(title);
            n.setMessagePreview(message.length() > 150 ? message.substring(0, 150) + "..." : message);
            n.setFullMessage(message);
            n.setSenderName("Admin");   // or resolve the sender's name via UserService
            list.add(n);
        }

        // 3. Bulk insert
        notificationDAO.bulkInsert(list);
    }
}