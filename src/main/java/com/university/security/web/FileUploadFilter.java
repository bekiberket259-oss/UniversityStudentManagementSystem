package com.university.security.web;

import com.university.util.ConfigReader;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Properties;

//@WebFilter(urlPatterns = {"/document/upload", "/student/uploadPhoto"})
public class FileUploadFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(FileUploadFilter.class);
    private long maxFileSize;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        Properties props = ConfigReader.loadProperties("security.properties");
        maxFileSize = Long.parseLong(
                ConfigReader.getProperty(props, "upload.max.file.size", String.valueOf(5 * 1024 * 1024)));
        logger.info("FileUploadFilter initialised (max size: {} bytes)", maxFileSize);
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        if (!request.getContentType().toLowerCase().startsWith("multipart/")) {
            chain.doFilter(req, res);
            return;
        }

        long contentLength = request.getContentLengthLong();
        if (contentLength > maxFileSize) {
            logger.warn("File upload too large: {} bytes from IP {}", contentLength, request.getRemoteAddr());
            response.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "File exceeds maximum allowed size of " + (maxFileSize / 1024 / 1024) + " MB");
            return;
        }
        chain.doFilter(req, res);
    }

    @Override
    public void destroy() { /* nothing */ }
}