package com.university.util;

import jakarta.servlet.http.HttpSession;

public class FlashMessageUtil {
    private static final String SUCCESS_KEY = "flashSuccessMessage";
    private static final String ERROR_KEY = "flashErrorMessage";

    /**
     * Store a success message in the session (survives redirect).
     */
    public static void setSuccessMessage(HttpSession session, String message) {
        session.setAttribute(SUCCESS_KEY, message);
    }

    /**
     * Store an error message in the session (survives redirect).
     */
    public static void setErrorMessage(HttpSession session, String message) {
        session.setAttribute(ERROR_KEY, message);
    }

    /**
     * Retrieve and remove the success message from the session.
     */
    public static String consumeSuccessMessage(HttpSession session) {
        Object msg = session.getAttribute(SUCCESS_KEY);
        if (msg != null) {
            session.removeAttribute(SUCCESS_KEY);
            return (String) msg;
        }
        return null;
    }

    /**
     * Retrieve and remove the error message from the session.
     */
    public static String consumeErrorMessage(HttpSession session) {
        Object msg = session.getAttribute(ERROR_KEY);
        if (msg != null) {
            session.removeAttribute(ERROR_KEY);
            return (String) msg;
        }
        return null;
    }
}