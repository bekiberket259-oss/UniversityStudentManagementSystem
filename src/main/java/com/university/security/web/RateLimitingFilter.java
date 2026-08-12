package com.university.security.web;

import com.google.common.util.concurrent.RateLimiter;
import com.university.util.ConfigReader;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

//@WebFilter(urlPatterns = "/login")
public class RateLimitingFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitingFilter.class);

    private double permitsPerSecond;

    private final Map<String, RateLimiter> limiters = new ConcurrentHashMap<>();

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Properties props = ConfigReader.loadProperties("security.properties");
        permitsPerSecond = Double.parseDouble(
                ConfigReader.getProperty(props, "rate.limit.login.permitsPerSecond", "0.2"));
        logger.info("RateLimitingFilter initialised with {} permits/sec", permitsPerSecond);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String clientIp = request.getRemoteAddr();
        RateLimiter limiter = limiters.computeIfAbsent(clientIp,
                k -> RateLimiter.create(permitsPerSecond));

        if (!limiter.tryAcquire(0, TimeUnit.SECONDS)) {
            logger.warn("Rate limit exceeded for IP {}", clientIp);
            response.setStatus(429);
            response.getWriter().write("Too many login attempts. Please try again later.");
            return;
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() { /* nothing */ }
}