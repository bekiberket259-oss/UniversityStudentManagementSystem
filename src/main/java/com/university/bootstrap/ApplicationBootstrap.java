package com.university.bootstrap;

import com.university.async.TaskExecutor;
import com.university.cache.CacheManager;
import com.university.cache.EhcacheProvider;
import com.university.database.DBConnection;
import com.university.health.HealthService;
import jakarta.servlet.ServletContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Orchestrates the entire application startup and shutdown sequence.
 * <p>
 * Startup order: Database → Config → Cache → Schedulers → Health → RMI
 */
public class ApplicationBootstrap {

    private static final Logger logger = LoggerFactory.getLogger(ApplicationBootstrap.class);

    private SchedulerManager schedulerManager;

    public void start(ServletContext ctx) {
        long startTime = System.currentTimeMillis();
        ApplicationInfo.printBanner();

        try {
            // 1. Database (fail‑fast)
            initDatabase();
            // 2. Configuration (loads once into ConfigManager)
            ConfigManager.getInstance().load();
            // 3. Cache layer (non‑critical)
            initCache();
            // 4. Start background schedulers (non‑critical)
            schedulerManager = new SchedulerManager();
            schedulerManager.start();
            // 5. Health service initialization
            HealthService.getInstance().checkAll();
            // 6. RMI client (placeholder)
            initRmiClient();
        } catch (RuntimeException e) {
            logger.error("Fatal startup error, application unavailable", e);
            throw e;
        }

        long duration = System.currentTimeMillis() - startTime;
        logger.info("Application started successfully in {} ms", duration);

        // Public context attributes (non‑sensitive, e.g., for UI)
        ctx.setAttribute("appStartTime", startTime);
        ctx.setAttribute("environment", ConfigManager.getInstance().getEnvironment());
    }

    public void shutdown() {
        logger.info("Shutting down University USMS...");
        stopSchedulers();
        shutdownRmiClient();
        CacheManager.shutdown();
        try { DBConnection.shutdown(); } catch (Exception e) { logger.error("DB shutdown failed", e); }
        TaskExecutor.shutdown();
        logger.info("Shutdown complete.");
    }

    private void initDatabase() {
        logger.info("Initializing database...");
        DBConnection.init();
    }

    private void initCache() {
        try {
            CacheManager.init(new EhcacheProvider());
            logger.info("Cache initialized.");
        } catch (Exception e) {
            logger.warn("Cache initialization failed – continuing without cache", e);
        }
    }

    private void initRmiClient() {
        // Placeholder for RMIClient
    }

    private void stopSchedulers() {
        if (schedulerManager != null) {
            try { schedulerManager.stop(); } catch (Exception e) { logger.warn("Scheduler stop failed", e); }
        }
    }

    private void shutdownRmiClient() {
        // Placeholder
    }
}