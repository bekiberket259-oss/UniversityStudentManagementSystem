package com.university.workflow;

import com.university.dao.WorkflowApprovalDAO;
import com.university.model.WorkflowApproval;
import com.university.model.WorkflowApproval.ApprovalStatus;
import com.university.model.WorkflowApproval.ApprovalType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.Map;

/**
 * Core state machine that drives the approval process.
 * Holds a registry of workflow strategies and delegates to them.
 */
public class WorkflowEngine {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowEngine.class);
    private final WorkflowApprovalDAO dao;
    private final Map<ApprovalType, Workflow> strategies = new EnumMap<>(ApprovalType.class);

    public WorkflowEngine(WorkflowApprovalDAO dao) {
        this.dao = dao;
    }

    /**
     * Registers a workflow strategy for a specific approval type.
     */
    public void registerStrategy(ApprovalType type, Workflow workflow) {
        strategies.put(type, workflow);
    }

    /**
     * Submits a new request: persists it, assigns an approver (if possible), and returns the ID.
     */
    public Long submitRequest(ApprovalRequest request) {
        if (request == null) {
            throw new WorkflowException("ApprovalRequest must not be null");
        }
        request.validate();   // will throw WorkflowException if invalid

        WorkflowApproval approval = new WorkflowApproval();
        approval.setRequesterId(request.getRequesterId());
        approval.setType(request.getType());   // direct enum, no valueOf needed
        approval.setDataJson(request.getDataJson());
        approval.setComments(request.getComments());
        approval.setStatus(ApprovalStatus.PENDING);

        Workflow strategy = strategies.get(approval.getType());
        if (strategy != null) {
            Long approverId = strategy.determineApprover(approval);
            approval.setApproverId(approverId);
        }

        Long id = dao.insert(approval);
        logger.info("Workflow request {} submitted: type={}, requester={}", id, approval.getType(), request.getRequesterId());
        return id;
    }

    /**
     * Approves a request and executes the associated business action.
     * @throws WorkflowException if the request is not found, not pending, or the business action fails
     */
    public void approveRequest(Long requestId, Long approverId, String comments) throws WorkflowException {
        WorkflowApproval approval = dao.findById(requestId)
                .orElseThrow(() -> new WorkflowException("Request not found: " + requestId));
        if (approval.getStatus() != ApprovalStatus.PENDING) {
            throw new WorkflowException("Request is not in PENDING state");
        }

        approval.setStatus(ApprovalStatus.APPROVED);
        approval.setApproverId(approverId);
        approval.setComments(comments);
        approval.setResolvedAt(java.time.LocalDateTime.now());
        dao.updateStatus(approval);

        Workflow strategy = strategies.get(approval.getType());
        if (strategy != null) {
            try {
                strategy.onApproved(approval);
            } catch (Exception e) {
                logger.error("Business action failed for approved request {}", requestId, e);
                throw new WorkflowException("Business action failed: " + e.getMessage(), e);
            }
        }
        logger.info("Request {} approved by {}", requestId, approverId);
    }

    /**
     * Rejects a request.
     * @throws WorkflowException if the request is not found or not pending
     */
    public void rejectRequest(Long requestId, Long approverId, String reason) {
        WorkflowApproval approval = dao.findById(requestId)
                .orElseThrow(() -> new WorkflowException("Request not found: " + requestId));
        if (approval.getStatus() != ApprovalStatus.PENDING) {
            throw new WorkflowException("Request is not in PENDING state");
        }

        approval.setStatus(ApprovalStatus.REJECTED);
        approval.setApproverId(approverId);
        approval.setComments(reason);
        approval.setResolvedAt(java.time.LocalDateTime.now());
        dao.updateStatus(approval);

        Workflow strategy = strategies.get(approval.getType());
        if (strategy != null) {
            strategy.onRejected(approval);
        }
        logger.info("Request {} rejected by {}", requestId, approverId);
    }
}