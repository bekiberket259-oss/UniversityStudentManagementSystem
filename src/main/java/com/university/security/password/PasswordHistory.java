package com.university.security.password;

import com.university.security.PasswordHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

public class PasswordHistory {

    private static final Logger logger =
            LoggerFactory.getLogger(PasswordHistory.class);

    private final PasswordPolicy policy;
    private final PasswordHistoryDAO dao;

    private final Map<Long, Deque<String>> cache =
            new ConcurrentHashMap<>();


    public PasswordHistory() {
        this(new PasswordPolicy(), null);
    }


    public PasswordHistory(
            PasswordPolicy policy,
            PasswordHistoryDAO dao
    ) {
        this.policy = policy;
        this.dao = dao;
    }


    /**
     * Check whether a password was used previously.
     */
    public boolean isPreviouslyUsed(
            Long userId,
            String newPassword
    ) {

        if (userId == null || newPassword == null) {
            return false;
        }


        // 1. Check memory cache
        Deque<String> cached = cache.get(userId);

        if (cached != null) {

            for (String hash : cached) {

                if (PasswordHasher.verify(newPassword, hash)) {
                    return true;
                }
            }
        }


        // 2. Check database history
        if (dao != null) {

            List<String> dbHashes =
                    dao.getRecentHashes(
                            userId,
                            policy.getHistorySize()
                    );


            if (dbHashes != null) {

                for (String hash : dbHashes) {

                    if (PasswordHasher.verify(newPassword, hash)) {

                        refreshCache(userId, dbHashes);

                        return true;
                    }
                }


                // Update cache even when password not found
                refreshCache(userId, dbHashes);
            }
        }


        return false;
    }



    /**
     * Store a new password hash.
     */
    public void recordPassword(
            Long userId,
            String passwordHash
    ) {

        if (userId == null ||
                passwordHash == null ||
                !passwordHash.startsWith("$2")) {

            throw new IllegalArgumentException(
                    "Invalid BCrypt hash"
            );
        }


        Deque<String> deque =
                cache.computeIfAbsent(
                        userId,
                        k -> new ConcurrentLinkedDeque<>()
                );


        deque.addFirst(passwordHash);


        while (deque.size() > policy.getHistorySize()) {
            deque.removeLast();
        }


        if (dao != null) {

            dao.insert(
                    userId,
                    passwordHash,
                    LocalDateTime.now()
            );
        }


        logger.debug(
                "Password history recorded for user {}",
                userId
        );
    }



    /**
     * Remove password history.
     */
    public void clearHistory(Long userId) {

        if (userId == null) {
            return;
        }


        cache.remove(userId);


        if (dao != null) {
            dao.deleteAllForUser(userId);
        }
    }



    private void refreshCache(
            Long userId,
            List<String> hashes
    ) {

        Deque<String> deque =
                cache.computeIfAbsent(
                        userId,
                        k -> new ConcurrentLinkedDeque<>()
                );


        deque.clear();
        deque.addAll(hashes);
    }



    int internalCacheSize(Long userId) {

        Deque<String> d = cache.get(userId);

        return d == null ? 0 : d.size();
    }
}