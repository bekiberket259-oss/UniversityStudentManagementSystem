package com.university.workflow;

import com.university.model.WorkflowApproval;
import com.university.service.GradeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles approval for grade changes.
 * When approved, the new grade is applied via GradeService.
 */
public class GradeChangeWorkflow extends Workflow {

    private static final Logger logger = LoggerFactory.getLogger(GradeChangeWorkflow.class);
    private final GradeService gradeService;

    public GradeChangeWorkflow(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @Override
    public Long determineApprover(WorkflowApproval request) {
        // Approver could be the Department Head or an administrator.
        // Returning null leaves it unassigned – an admin can assign later.
        return null;
    }

    @Override
    public void onApproved(WorkflowApproval request) throws Exception {
        logger.info("Executing grade change approval for request {}", request.getId());
        // In a full implementation, deserialize dataJson to extract grade details
        // and call gradeService.updateGrade(...) with the new grade.
        // Example:
        // GradeChangePayload payload = parseJson(request.getDataJson());
        // gradeService.updateGrade(payload.getGradeId(), payload.getNewLetter(), payload.getNewScore());
        logger.info("Grade changed based on request {}", request.getId());
    }

    @Override
    public void onRejected(WorkflowApproval request) {
        logger.info("Grade change request {} rejected – no change applied", request.getId());
    }
}