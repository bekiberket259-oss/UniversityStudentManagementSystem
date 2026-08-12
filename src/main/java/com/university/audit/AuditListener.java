package com.university.audit;

/**
 * Interface for components that want to be notified of auditable events.
 * Implementations can write to the database, log files, or external systems.
 */
@FunctionalInterface
public interface AuditListener {

    /**
     * Called when an auditable event occurs.
     *
     * @param event the event containing all relevant information
     */
    void onAuditEvent(AuditEvent event);
}