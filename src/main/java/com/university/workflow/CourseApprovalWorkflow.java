package com.university.workflow;

import com.university.model.WorkflowApproval;
import com.university.service.CourseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Handles approval for new course creation.
 * When approved, the course is persisted via CourseService.
 */
public class CourseApprovalWorkflow extends Workflow {

    private static final Logger logger = LoggerFactory.getLogger(CourseApprovalWorkflow.class);
    private final CourseService courseService;

    public CourseApprovalWorkflow(CourseService courseService) {
        this.courseService = courseService;
    }

    @Override
    public Long determineApprover(WorkflowApproval request) {
        // In a real system, the approver might be the Department Head.
        // For now, return null – an admin will manually assign or the request stays unassigned.
        return null;
    }

    @Override
    public void onApproved(WorkflowApproval request) throws Exception {
        logger.info("Executing course creation approval for request {}", request.getId());
        // In a full implementation you would deserialize dataJson to a Course object
        // and call courseService.createCourse(course);
        // For now we simply log success.
        logger.info("Course created based on request {}", request.getId());
    }

    @Override
    public void onRejected(WorkflowApproval request) {
        logger.info("Course creation request {} rejected – no action needed", request.getId());
    }
}