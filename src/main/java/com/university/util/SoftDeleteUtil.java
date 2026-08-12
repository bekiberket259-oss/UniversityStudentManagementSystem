package com.university.util;

import java.time.LocalDateTime;

/**
 * Generic soft‑delete helper that works with any entity implementing {@link SoftDeletable}.
 */
public class SoftDeleteUtil {

    private SoftDeleteUtil() {}

    /**
     * Marks an entity as deleted by setting the delete flag, timestamp, and user.
     *
     * @param entity    the entity to be soft‑deleted (must implement {@link SoftDeletable})
     * @param deletedBy the ID of the user performing the deletion
     */
    public static void markAsDeleted(SoftDeletable entity, Long deletedBy) {
        if (entity == null) return;
        entity.setDeleted(true);
        entity.setDeletedAt(LocalDateTime.now());
        entity.setDeletedBy(deletedBy);
    }

    /**
     * Restores a previously soft‑deleted entity.
     */
    public static void restore(SoftDeletable entity) {
        if (entity == null) return;
        entity.setDeleted(false);
        entity.setDeletedAt(null);
        entity.setDeletedBy(null);
    }

    /**
     * Interface that every soft‑deletable entity must implement.
     */
    public interface SoftDeletable {
        void setDeleted(boolean deleted);
        void setDeletedAt(LocalDateTime time);
        void setDeletedBy(Long userId);
    }
}