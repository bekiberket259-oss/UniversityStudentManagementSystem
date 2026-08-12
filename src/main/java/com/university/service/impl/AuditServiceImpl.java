package com.university.service.impl;

import com.university.dao.AuditLogDAO;
import com.university.dao.impl.AuditLogDAOImpl;
import com.university.model.AuditLog;
import com.university.model.User;
import com.university.service.AuditService;

import java.time.LocalDateTime;
import java.util.List;

public class AuditServiceImpl implements AuditService {

    private final AuditLogDAO auditLogDAO = new AuditLogDAOImpl();

    @Override
    public void logLogin(Long userId, String ipAddress, boolean success) {
        AuditLog log = new AuditLog(null, userId, success ? "LOGIN_SUCCESS" : "LOGIN_FAILED", "users", userId, null, null, ipAddress, LocalDateTime.now());
        auditLogDAO.insert(log);
    }

    @Override
    public void logLogout(User user) {
        AuditLog log = new AuditLog(null, user.getId(), "LOGOUT", "users", user.getId(), null, null, "system", LocalDateTime.now());
        auditLogDAO.insert(log);
    }

    @Override
    public void logAction(Long userId, String action, String tableName, Long recordId, String oldValue, String newValue, String ipAddress) {
        AuditLog log = new AuditLog(null, userId, action, tableName, recordId, oldValue, newValue, ipAddress, LocalDateTime.now());
        auditLogDAO.insert(log);
    }

    @Override
    public List<AuditLog> getLogsForUser(Long userId, int page, int pageSize) {
        return auditLogDAO.findByUserId(userId, page, pageSize);
    }

    @Override
    public List<AuditLog> getLogsByTimeRange(LocalDateTime start, LocalDateTime end, int page, int pageSize) {
        return auditLogDAO.findByTimeRange(start, end, page, pageSize);
    }

    @Override
    public long countAll() {
        return auditLogDAO.countAll();
    }
}