package com.university.security.csrf;

/**
 * Centralised constants for CSRF protection.
 */
public final class CsrfConstants {

    private CsrfConstants() {}

    /** Key used to store the CSRF token in the HTTP session. */
    public static final String CSRF_SESSION_KEY = "csrfToken";

    /** Maximum allowed length of a submitted CSRF token. */
    public static final int MAX_TOKEN_LENGTH = 128;

    /** Request parameter name that carries the token (used in HTML forms). */
    public static final String DEFAULT_PARAMETER_NAME = "_csrf";

    /** HTTP header name that carries the token (used for AJAX calls). */
    public static final String DEFAULT_HEADER_NAME = "X-CSRF-TOKEN";
}