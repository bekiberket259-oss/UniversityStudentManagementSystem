package com.university.util;

/**
 * Application‑wide constants, grouped by domain.
 */
public final class Constants {

    private Constants() {}

    /** Role identifiers */
    public static final class Role {
        public static final String ADMIN      = "ADMIN";
        public static final String REGISTRAR  = "REGISTRAR";
        public static final String INSTRUCTOR = "INSTRUCTOR";
        public static final String STUDENT    = "STUDENT";
        public static final String AUDITOR    = "AUDITOR";
        private Role() {}
    }

    /** HTTP session and request attribute keys */
    public static final class Session {
        public static final String USER         = "user";
        public static final String ROLE         = "role";
        public static final String CSRF_TOKEN   = "csrfToken";
        public static final String PRE_2FA_USER = "pre2faUser";
        private Session() {}
    }

    /** Request attribute keys */
    public static final class Attr {
        public static final String ERROR   = "error";
        public static final String MESSAGE = "message";
        public static final String SUCCESS = "success";
        private Attr() {}
    }

    /** Pagination defaults */
    public static final class Page {
        public static final int DEFAULT_SIZE = 20;
        public static final int MAX_SIZE     = 100;
        private Page() {}
    }

    /** Cache names */
    public static final class Cache {
        public static final String STUDENT    = "studentCache";
        public static final String DEPARTMENT = "departmentCache";
        public static final String USER       = "userCache";
        private Cache() {}
    }
}