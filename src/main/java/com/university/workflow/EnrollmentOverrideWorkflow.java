package com.university.workflow;

import com.university.model.WorkflowApproval;
import com.university.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles special enrollment overrides (e.g., adding a student to a full course).
 */
public class EnrollmentOverrideWorkflow extends Workflow {

    private static final Logger logger = LoggerFactory.getLogger(EnrollmentOverrideWorkflow.class);
    private final EnrollmentService enrollmentService;

    public EnrollmentOverrideWorkflow(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @Override
    public Long determineApprover(WorkflowApproval request) {
        // Approver could be the Registrar or an admin.
        return null;
    }

    @Override
    public void onApproved(WorkflowApproval request) throws Exception {
        logger.info("Executing enrollment override for request {}", request.getId());
        // Deserialize dataJson to get studentId and courseOfferingId,
        // then call enrollmentService.enrollStudent(studentId, offeringId)
        logger.info("Enrollment override approved for request {}", request.getId());
    }

    @Override
    public void onRejected(WorkflowApproval request) {
        logger.info("Enrollment override request {} rejected", request.getId());
    }
}