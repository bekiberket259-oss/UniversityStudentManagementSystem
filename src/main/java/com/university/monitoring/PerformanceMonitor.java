package com.university.monitoring;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Simple filter that records response times and request counts.
 * Can be extended to expose metrics via a servlet.
 */
@WebFilter(urlPatterns = "/*")
public class PerformanceMonitor implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(PerformanceMonitor.class);
    private static final AtomicLong requestCount = new AtomicLong(0);
    private static final ConcurrentHashMap<String, Long> lastRequestTime = new ConcurrentHashMap<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        logger.info("PerformanceMonitor filter initialised");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        long start = System.currentTimeMillis();
        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            requestCount.incrementAndGet();
            String uri = ((HttpServletRequest) request).getRequestURI();
            lastRequestTime.put(uri, duration);
            if (duration > 500) {
                logger.warn("Slow request: {} took {} ms", uri, duration);
            }
        }
    }

    @Override
    public void destroy() {
        logger.info("PerformanceMonitor filter destroyed");
    }

    /** Returns the total number of requests since startup. */
    public static long getRequestCount() {
        return requestCount.get();
    }

    /** Returns the last recorded response time for a given URI, or -1 if unknown. */
    public static long getLastRequestTime(String uri) {
        return lastRequestTime.getOrDefault(uri, -1L);
    }
}