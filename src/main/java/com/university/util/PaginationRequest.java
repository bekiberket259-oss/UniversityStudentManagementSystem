package com.university.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Immutable pagination and sorting parameters extracted from a request.
 */
public class PaginationRequest {

    private final int page;
    private final int size;
    private final String sortBy;
    private final boolean ascending;

    public PaginationRequest(int page, int size, String sortBy, boolean ascending) {
        this.page = page;
        this.size = size;
        this.sortBy = sortBy;
        this.ascending = ascending;
    }

    public int getPage() { return page; }
    public int getSize() { return size; }
    public String getSortBy() { return sortBy; }
    public boolean isAscending() { return ascending; }

    /** Convenience factory from HTTP request parameters. */
    public static PaginationRequest from(HttpServletRequest request) {
        int page = parsePage(request);
        int size = parseSize(request);
        String sortBy = request.getParameter("sort");
        String order = request.getParameter("order");
        boolean asc = order == null || "asc".equalsIgnoreCase(order);
        return new PaginationRequest(page, size, sortBy, asc);
    }

    private static int parsePage(HttpServletRequest req) {
        String p = req.getParameter("page");
        if (p == null || p.isBlank()) return 1;
        try { return Math.max(1, Integer.parseInt(p.trim())); }
        catch (NumberFormatException e) { return 1; }
    }

    private static int parseSize(HttpServletRequest req) {
        String s = req.getParameter("size");
        if (s == null || s.isBlank()) return Constants.Page.DEFAULT_SIZE;
        try {
            int size = Integer.parseInt(s.trim());
            return Math.min(Constants.Page.MAX_SIZE, Math.max(1, size));
        } catch (NumberFormatException e) {
            return Constants.Page.DEFAULT_SIZE;
        }
    }
}