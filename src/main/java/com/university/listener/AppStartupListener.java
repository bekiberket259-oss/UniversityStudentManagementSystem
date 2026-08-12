package com.university.listener;

import com.university.cache.CacheManager;
import com.university.cache.EhcacheProvider;
import com.university.database.DBConnection;
import com.university.service.*;
import com.university.service.impl.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application lifecycle listener.
 * <p>
 * Initialises all enterprise resources on startup and cleans them up on shutdown.
 * Each step is wrapped in its own try‑catch so that a failure in one subsystem
 * does not prevent the application from starting.
 * </p>
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppStartupListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();

        logger.info("============================================");
        logger.info(" University USMS Application Starting...");
        logger.info("============================================");

        // 1. Database pool – fail‑fast (optional: make it non‑fatal if you prefer)
        initDatabase(ctx);

        // 2. Cache layer (non‑critical)
        initCache(ctx);

        // 3. Register all services – this is what LoginServlet, dashboard servlets, etc. need
        initServices(ctx);

        // 4. Load configuration (non‑critical)
        loadConfiguration(ctx);

        // 5. Start background schedulers (non‑critical)
        startSchedulers(ctx);

        // 6. Record application start time
        ctx.setAttribute("appStartTime", System.currentTimeMillis());
        ctx.setAttribute("activeSessions", 0);

        logger.info("============================================");
        logger.info(" University USMS Application Started Successfully");
        logger.info("============================================");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("============================================");
        logger.info(" University USMS Application Shutting Down...");
        logger.info("============================================");

        // Shutdown in reverse order
        stopSchedulers();
        CacheManager.shutdown();
        try { DBConnection.shutdown(); } catch (Exception e) { logger.error("DB shutdown failed", e); }
        try { com.university.async.TaskExecutor.shutdown(); } catch (Exception e) { logger.warn("Async shutdown failed", e); }

        logger.info("University USMS Application Stopped.");
    }

    // ---- Private helpers ----

    private void initDatabase(ServletContext ctx) {
        try {
            DBConnection.init();
            ctx.setAttribute("dbStatus", "UP");
            logger.info("Database pool initialised.");
        } catch (Exception e) {
            logger.error("Database not available – running without DB", e);
            ctx.setAttribute("dbStatus", "DOWN");
            // Do NOT throw – allow application to start
        }
    }

    private void initCache(ServletContext ctx) {
        try {
            CacheManager.init(new EhcacheProvider());
            logger.info("Cache layer initialised.");
        } catch (Exception e) {
            logger.warn("Cache initialisation failed – running without cache", e);
        }
    }

    private void initServices(ServletContext ctx) {
        // Create service implementations and store them in the context
        ctx.setAttribute("userService",          new UserServiceImpl());
        ctx.setAttribute("studentService",       new StudentServiceImpl());
        ctx.setAttribute("courseService",        new CourseServiceImpl());
        ctx.setAttribute("enrollmentService",    new EnrollmentServiceImpl());
        ctx.setAttribute("gradeService",         new GradeServiceImpl());
        ctx.setAttribute("attendanceService",    new AttendanceServiceImpl());
        ctx.setAttribute("notificationService",  new NotificationServiceImpl());
        ctx.setAttribute("reportService",        new ReportServiceImpl());
        ctx.setAttribute("auditService",         new AuditServiceImpl());
        ctx.setAttribute("campusService",        new CampusServiceImpl());
        ctx.setAttribute("loginHistoryService",  new LoginHistoryServiceImpl());
        ctx.setAttribute("transcriptService",    new TranscriptServiceImpl());
        // Add any other services you need (e.g., WorkflowService, SearchService)
        logger.info("All services registered in ServletContext.");
    }

    private void loadConfiguration(ServletContext ctx) {
        try {
            ctx.setAttribute("supportEmail", com.university.util.ConfigReader
                    .loadProperties("email.properties").getProperty("support.email", "support@dmu.edu.et"));
            ctx.setAttribute("supportPhone", com.university.util.ConfigReader
                    .loadProperties("email.properties").getProperty("support.phone", "+251-123-456789"));
        } catch (Exception e) {
            logger.warn("Could not load email configuration", e);
        }
    }

    // Placeholder for background schedulers (if you want to start them elsewhere, uncomment)
    private void startSchedulers(ServletContext ctx) {
        // try {
        //     new com.university.backup.BackupScheduler().start();
        //     new com.university.archive.ArchiveScheduler().start();
        //     logger.info("Background schedulers started.");
        // } catch (Exception e) {
        //     logger.warn("Schedulers failed to start", e);
        // }
    }

    private void stopSchedulers() {
        // if (backupScheduler != null) backupScheduler.stop();
        // if (archiveScheduler != null) archiveScheduler.stop();
    }
}