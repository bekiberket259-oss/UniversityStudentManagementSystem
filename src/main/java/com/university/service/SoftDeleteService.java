package com.university.service;

/**
 * Generic soft‑delete operations that can be applied to any entity.
 */
public interface SoftDeleteService {

    /**
     * Soft‑deletes an entity by setting the deleted flag and timestamp.
     * @param tableName the affected database table
     * @param recordId  the primary key of the record
     * @param deletedBy the user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(String tableName, Long recordId, Long deletedBy);

    /**
     * Restores a previously soft‑deleted record.
     * @param tableName the affected table
     * @param recordId  the primary key
     * @return true if restored
     */
    boolean restore(String tableName, Long recordId);
}
