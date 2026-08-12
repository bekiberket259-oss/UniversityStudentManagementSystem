package com.university.workflow;

import com.university.model.WorkflowApproval;

/**
 * Abstract strategy for handling different approval workflows.
 * Subclasses implement the business logic for a specific approval type.
 */
public abstract class Workflow {

    /**
     * Determines the initial approver for a new request.
     * @param request the submitted request (already persisted)
     * @return user ID of the approver, or null if no automatic assignment is needed
     */
    public abstract Long determineApprover(WorkflowApproval request);

    /**
     * Called when a request is approved. Subclasses should execute the business action
     * (e.g., create the course, change the grade).
     * @param request the approved request
     * @throws Exception if the business action fails
     */
    public abstract void onApproved(WorkflowApproval request) throws Exception;

    /**
     * Called when a request is rejected. Subclasses may perform cleanup or logging.
     * @param request the rejected request
     */
    public abstract void onRejected(WorkflowApproval request);
}