package com.university.dao.impl;

import com.university.dao.WorkflowApprovalDAO;
import com.university.database.DBConnection;
import com.university.model.WorkflowApproval;
import com.university.model.WorkflowApproval.ApprovalStatus;
import com.university.model.WorkflowApproval.ApprovalType;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JDBC implementation of {@link WorkflowApprovalDAO}.
 */
public class WorkflowApprovalDAOImpl implements WorkflowApprovalDAO {

    private static final Logger logger = LoggerFactory.getLogger(WorkflowApprovalDAOImpl.class);

    private static final String INSERT =
        "INSERT INTO workflow_approvals (requester_id, approver_id, type, status, data_json, comments, created_at, resolved_at) " +
        "VALUES (?, ?, CAST(? AS approval_type), CAST(? AS approval_status), ?, ?, NOW(), NULL)";

    private static final String SELECT_BY_ID =
        "SELECT id, requester_id, approver_id, type, status, data_json, comments, created_at, resolved_at, deleted, deleted_at, deleted_by " +
        "FROM workflow_approvals WHERE id = ? AND deleted = false";

    private static final String SELECT_PENDING_BY_APPROVER =
        "SELECT ... FROM workflow_approvals WHERE approver_id = ? AND status = 'PENDING' AND deleted = false ORDER BY created_at LIMIT ? OFFSET ?";

    private static final String SELECT_BY_REQUESTER =
        "SELECT ... FROM workflow_approvals WHERE requester_id = ? AND deleted = false ORDER BY created_at DESC LIMIT ? OFFSET ?";

    private static final String UPDATE_STATUS =
        "UPDATE workflow_approvals SET status = CAST(? AS approval_status), comments = ?, resolved_at = ?, updated_at = NOW() WHERE id = ? AND deleted = false";

    private static final String SOFT_DELETE =
        "UPDATE workflow_approvals SET deleted = true, deleted_at = NOW(), deleted_by = ? WHERE id = ?";

    private static final String HARD_DELETE = "DELETE FROM workflow_approvals WHERE id = ?";

    private static final String COUNT_PENDING_BY_APPROVER =
        "SELECT COUNT(*) FROM workflow_approvals WHERE approver_id = ? AND status = 'PENDING' AND deleted = false";

    private static final String APPROVAL_COLUMNS =
        "id, requester_id, approver_id, type, status, data_json, comments, created_at, resolved_at, deleted, deleted_at, deleted_by";

    @Override
    public Long insert(WorkflowApproval approval) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, approval.getRequesterId());
            if (approval.getApproverId() != null) ps.setLong(2, approval.getApproverId());
            else ps.setNull(2, Types.BIGINT);
            ps.setString(3, approval.getType().name());
            ps.setString(4, ApprovalStatus.PENDING.name());
            ps.setString(5, approval.getDataJson());
            ps.setString(6, approval.getComments());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Creating workflow approval failed.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                else throw new SQLException("No ID obtained.");
            }
        } catch (SQLException e) {
            logger.error("Error inserting workflow approval: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<WorkflowApproval> findById(Long id) {
        String sql = "SELECT " + APPROVAL_COLUMNS + " FROM workflow_approvals WHERE id = ? AND deleted = false";
        return findSingle(sql, ps -> ps.setLong(1, id));
    }

    @Override
    public List<WorkflowApproval> findPendingByApprover(Long approverId, int page, int pageSize) {
        List<WorkflowApproval> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + APPROVAL_COLUMNS + " FROM workflow_approvals WHERE approver_id = ? AND status = 'PENDING' AND deleted = false ORDER BY created_at LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, approverId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding pending approvals: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<WorkflowApproval> findByRequester(Long requesterId, int page, int pageSize) {
        List<WorkflowApproval> list = new ArrayList<>();
        int offset = (page - 1) * pageSize;
        String sql = "SELECT " + APPROVAL_COLUMNS + " FROM workflow_approvals WHERE requester_id = ? AND deleted = false ORDER BY created_at DESC LIMIT ? OFFSET ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, requesterId);
            ps.setInt(2, pageSize);
            ps.setInt(3, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding approvals by requester: {}", e.getMessage(), e);
        }
        return list;
    }

    @Override
    public boolean updateStatus(WorkflowApproval approval) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, approval.getStatus().name());
            ps.setString(2, approval.getComments());
            if (approval.getResolvedAt() != null) ps.setTimestamp(3, Timestamp.valueOf(approval.getResolvedAt()));
            else if (approval.getStatus() != ApprovalStatus.PENDING) ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            else ps.setNull(3, Types.TIMESTAMP);
            ps.setLong(4, approval.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating workflow approval status: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean softDelete(Long approvalId, Long deletedBy) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SOFT_DELETE)) {
            ps.setLong(1, deletedBy);
            ps.setLong(2, approvalId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error soft deleting workflow approval: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public boolean hardDelete(Long approvalId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(HARD_DELETE)) {
            ps.setLong(1, approvalId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error hard deleting workflow approval: {}", e.getMessage(), e);
            return false;
        }
    }

    @Override
    public int countPendingByApprover(Long approverId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(COUNT_PENDING_BY_APPROVER)) {
            ps.setLong(1, approverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting pending approvals: {}", e.getMessage(), e);
        }
        return 0;
    }

    private Optional<WorkflowApproval> findSingle(String sql, PreparedStatementSetter setter) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.setParameters(ps);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            logger.error("Error finding single workflow approval: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private WorkflowApproval mapRow(ResultSet rs) throws SQLException {
        WorkflowApproval w = new WorkflowApproval();
        w.setId(rs.getLong("id"));
        w.setRequesterId(rs.getLong("requester_id"));
        long approverId = rs.getLong("approver_id");
        w.setApproverId(rs.wasNull() ? null : approverId);
        w.setType(ApprovalType.valueOf(rs.getString("type")));
        w.setStatus(ApprovalStatus.valueOf(rs.getString("status")));
        w.setDataJson(rs.getString("data_json"));
        w.setComments(rs.getString("comments"));
        w.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        Timestamp resolved = rs.getTimestamp("resolved_at");
        if (resolved != null) w.setResolvedAt(resolved.toLocalDateTime());
        w.setDeleted(rs.getBoolean("deleted"));
        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) w.setDeletedAt(deletedAt.toLocalDateTime());
        long deletedBy = rs.getLong("deleted_by");
        if (!rs.wasNull()) w.setDeletedBy(deletedBy);
        return w;
    }

    @FunctionalInterface
    private interface PreparedStatementSetter {
        void setParameters(PreparedStatement ps) throws SQLException;
    }
}
