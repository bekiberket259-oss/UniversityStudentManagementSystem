package com.university.workflow;

import com.university.model.WorkflowApproval.ApprovalType;
import java.io.Serializable;
import java.util.Objects;

/**
 * Immutable Data Transfer Object for initiating a workflow request.
 */
public final class ApprovalRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long requesterId;
    private final ApprovalType type;
    private final String dataJson;
    private final String comments;

    // ---------- private constructor ----------
    private ApprovalRequest(Long requesterId, ApprovalType type, String dataJson, String comments) {
        this.requesterId = Objects.requireNonNull(requesterId, "requesterId must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.dataJson = Objects.requireNonNull(dataJson, "dataJson must not be null");
        this.comments = comments;   // nullable
    }

    public Long getRequesterId() { return requesterId; }
    public ApprovalType getType() { return type; }
    public String getDataJson() { return dataJson; }
    public String getComments() { return comments; }

    public void validate() {
        if (requesterId <= 0) {
            throw new WorkflowException("Invalid requester ID");
        }
        if (dataJson.isBlank()) {
            throw new WorkflowException("dataJson must not be blank");
        }
        if (!dataJson.trim().startsWith("{") && !dataJson.trim().startsWith("[")) {
            throw new WorkflowException("dataJson does not appear to be valid JSON");
        }
    }

    // ---------- Builder ----------
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long requesterId;
        private ApprovalType type;
        private String dataJson;
        private String comments;

        public Builder requesterId(Long requesterId) { this.requesterId = requesterId; return this; }
        public Builder type(ApprovalType type) { this.type = type; return this; }
        public Builder dataJson(String dataJson) { this.dataJson = dataJson; return this; }
        public Builder comments(String comments) { this.comments = comments; return this; }

        public ApprovalRequest build() {
            return new ApprovalRequest(requesterId, type, dataJson, comments);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ApprovalRequest that)) return false;
        return Objects.equals(requesterId, that.requesterId) &&
               type == that.type &&
               Objects.equals(dataJson, that.dataJson);
    }

    @Override
    public int hashCode() {
        return Objects.hash(requesterId, type, dataJson);
    }

    @Override
    public String toString() {
        return "ApprovalRequest{" +
                "requesterId=" + requesterId +
                ", type=" + type +
                '}';
    }
}