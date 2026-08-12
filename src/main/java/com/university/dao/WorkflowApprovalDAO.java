package com.university.dao;

import com.university.model.WorkflowApproval;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link WorkflowApproval} requests.
 * Manages approval workflows for course creation, grade changes, etc.
 */
public interface WorkflowApprovalDAO {

    /**
     * Inserts a new approval request.
     * @param approval the approval request
     * @return the generated ID
     */
    Long insert(WorkflowApproval approval);

    /**
     * Finds an approval request by primary key.
     * @param id the approval ID
     * @return an {@link Optional} containing the request
     */
    Optional<WorkflowApproval> findById(Long id);

    /**
     * Retrieves all pending approval requests for a specific approver.
     * @param approverId the approver user ID
     * @param page page number
     * @param pageSize page size
     * @return list of pending approvals
     */
    List<WorkflowApproval> findPendingByApprover(Long approverId, int page, int pageSize);

    /**
     * Retrieves all requests submitted by a specific user.
     * @param requesterId the requester user ID
     * @param page page number
     * @param pageSize page size
     * @return list of requests
     */
    List<WorkflowApproval> findByRequester(Long requesterId, int page, int pageSize);

    /**
     * Updates the status and optionally the comments and resolved time.
     * @param approval the approval object with updated fields
     * @return true if successful
     */
    boolean updateStatus(WorkflowApproval approval);

    /**
     * Soft‑deletes an approval request.
     * @param approvalId the approval ID
     * @param deletedBy user ID performing the deletion
     * @return true if successful
     */
    boolean softDelete(Long approvalId, Long deletedBy);

    /**
     * Hard deletes an approval request permanently.
     * @param approvalId the approval ID
     * @return true if deleted
     */
    boolean hardDelete(Long approvalId);

    /**
     * Counts pending requests for a specific approver (for notification badges).
     * @param approverId the approver user ID
     * @return count of pending requests
     */
    int countPendingByApprover(Long approverId);
}