package com.university.service;

import com.university.model.WorkflowApproval;
import com.university.util.PaginationRequest;
import java.util.List;
import java.util.Optional;

/**
 * Business interface for approval workflow operations.
 */
public interface WorkflowService {

    Long submitRequest(WorkflowApproval request);

    void approveRequest(Long requestId, Long approverId, String comments);

    void rejectRequest(Long requestId, Long approverId, String reason);

    Optional<WorkflowApproval> getRequestById(Long requestId);

    List<WorkflowApproval> getPendingRequests(Long approverId, PaginationRequest pagination);

    List<WorkflowApproval> getRequestsByRequester(Long requesterId, PaginationRequest pagination);

    int countPending(Long approverId);
}