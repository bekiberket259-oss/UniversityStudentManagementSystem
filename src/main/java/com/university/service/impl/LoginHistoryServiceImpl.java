package com.university.service.impl;

import com.university.dao.LoginHistoryDAO;
import com.university.dao.impl.LoginHistoryDAOImpl;
import com.university.model.LoginHistory;
import com.university.service.LoginHistoryService;

import java.time.LocalDateTime;
import java.util.List;

public class LoginHistoryServiceImpl implements LoginHistoryService {

    private final LoginHistoryDAO loginHistoryDAO = new LoginHistoryDAOImpl();

    @Override
    public void recordLogin(Long userId, String ipAddress, String userAgent, boolean successful) {
        LoginHistory h = new LoginHistory();
        h.setUserId(userId);
        h.setIpAddress(ipAddress);
        h.setDevice(userAgent);   // simplified
        h.setBrowser(userAgent);
        h.setLoginTime(LocalDateTime.now());
        h.setSuccessful(successful);
        loginHistoryDAO.insert(h);
    }

    @Override
    public void recordLogout(Long userId) {
        loginHistoryDAO.recordLogout(userId, null);
    }

    @Override
    public LoginHistory getLastSuccessfulLogin(Long userId) {
        return loginHistoryDAO.findLastSuccessfulLogin(userId);
    }

    @Override
    public List<LoginHistory> getLoginHistoryForUser(Long userId, int page, int pageSize) {
        return loginHistoryDAO.findByUserId(userId, page, pageSize);
    }

    @Override
    public int countFailedAttemptsSince(Long userId, LocalDateTime since) {
        return loginHistoryDAO.countFailedAttemptsSince(userId, since);
    }

    @Override
    public void purgeOldRecords(LocalDateTime olderThan) {
        loginHistoryDAO.purgeOldRecords(olderThan);
    }
}