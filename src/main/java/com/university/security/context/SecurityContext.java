package com.university.security.context;

/**
 * Thread‑local security context.
 * Set by the authentication filter after successful login, cleared after request.
 */
public class SecurityContext {

    private static final ThreadLocal<CurrentUser> CURRENT_USER = new ThreadLocal<>();

    private SecurityContext() {}

    public static void setCurrentUser(CurrentUser user) {
        CURRENT_USER.set(user);
    }

    public static CurrentUser getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}