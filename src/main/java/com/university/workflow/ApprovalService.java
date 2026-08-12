package com.university.workflow;

import com.university.dao.WorkflowApprovalDAO;
import com.university.database.DBConnection;
import com.university.model.WorkflowApproval;
import com.university.service.WorkflowService;
import com.university.util.PaginationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public class ApprovalService implements WorkflowService {

    private static final Logger logger = LoggerFactory.getLogger(ApprovalService.class);
    private final WorkflowEngine engine;
    private final WorkflowApprovalDAO dao;

    public ApprovalService(WorkflowEngine engine, WorkflowApprovalDAO dao) {
        this.engine = engine;
        this.dao = dao;
    }

    @Override
    public Long submitRequest(WorkflowApproval request) {
        // Use the builder to create the immutable DTO
        ApprovalRequest dto = ApprovalRequest.builder()
                .requesterId(request.getRequesterId())
                .type(request.getType())          // already an ApprovalType enum
                .dataJson(request.getDataJson())
                .comments(request.getComments())
                .build();

        dto.validate();   // throws WorkflowException if invalid
        return engine.submitRequest(dto);
    }

    @Override
    public void approveRequest(Long requestId, Long approverId, String comments) {
        WorkflowApproval approval = dao.findById(requestId)
                .orElseThrow(() -> new WorkflowException("Request not found: " + requestId));
        if (approval.getApproverId() != null && !approval.getApproverId().equals(approverId)) {
            throw new WorkflowException("User " + approverId + " is not authorised to approve this request");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                engine.approveRequest(requestId, approverId, comments);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new WorkflowException("Approval failed: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            throw new WorkflowException("Database error during approval", e);
        }
    }

    @Override
    public void rejectRequest(Long requestId, Long approverId, String reason) {
        WorkflowApproval approval = dao.findById(requestId)
                .orElseThrow(() -> new WorkflowException("Request not found: " + requestId));
        if (approval.getApproverId() != null && !approval.getApproverId().equals(approverId)) {
            throw new WorkflowException("User " + approverId + " is not authorised to reject this request");
        }
        engine.rejectRequest(requestId, approverId, reason);
    }

    @Override
    public Optional<WorkflowApproval> getRequestById(Long requestId) {
        return dao.findById(requestId);
    }

    @Override
    public List<WorkflowApproval> getPendingRequests(Long approverId, PaginationRequest pagination) {
        return dao.findPendingByApprover(approverId, pagination.getPage(), pagination.getSize());
    }

    @Override
    public List<WorkflowApproval> getRequestsByRequester(Long requesterId, PaginationRequest pagination) {
        return dao.findByRequester(requesterId, pagination.getPage(), pagination.getSize());
    }

    @Override
    public int countPending(Long approverId) {
        return dao.countPendingByApprover(approverId);
    }
}