package com.university.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Extracts pagination parameters from requests (legacy helper).
 * Prefer using {@link PaginationRequest} for new code.
 */
public class PaginationHelper {

    private PaginationHelper() {}

    /** @deprecated Use {@link PaginationRequest#from(HttpServletRequest)} */
    @Deprecated
    public static int getPageParam(HttpServletRequest request) {
        return PaginationRequest.from(request).getPage();
    }

    /** @deprecated Use {@link PaginationRequest#from(HttpServletRequest)} */
    @Deprecated
    public static int getPageSize(HttpServletRequest request) {
        return PaginationRequest.from(request).getSize();
    }
}