package com.university.dao;

import com.university.model.CourseOffering;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for {@link CourseOffering} entities.
 *
 * Manages specific course instances offered in a semester.
 */
public interface CourseOfferingDAO {

    /**
     * Inserts a new course offering.
     * @param offering the course offering to insert
     * @return the generated offering ID
     */
    Long insert(CourseOffering offering);

    /**
     * Finds a course offering by its primary key.
     * @param id the offering ID
     * @return an Optional containing the offering if found
     */
    Optional<CourseOffering> findById(Long id);

    /**
     * Retrieves all non-deleted course offerings using pagination.
     * @param page page number, starting from 1
     * @param pageSize number of records per page
     * @return list of course offerings
     */
    List<CourseOffering> findAll(int page, int pageSize);

    /**
     * Retrieves all non-deleted offerings for a specific semester.
     * @param semesterId the semester ID
     * @param page page number, starting from 1
     * @param pageSize number of records per page
     * @return list of offerings
     */
    List<CourseOffering> findBySemester(Long semesterId, int page, int pageSize);

    /**
     * Retrieves all non-deleted offerings for a specific course.
     * @param courseId the course ID
     * @param page page number, starting from 1
     * @param pageSize number of records per page
     * @return list of offerings
     */
    List<CourseOffering> findByCourse(Long courseId, int page, int pageSize);

    /**
     * Retrieves all non-deleted offerings assigned to a specific instructor.
     * @param instructorId the instructor ID
     * @param page page number, starting from 1
     * @param pageSize number of records per page
     * @return list of offerings
     */
    List<CourseOffering> findByInstructor(Long instructorId, int page, int pageSize);

    /**
     * Updates an existing course offering.
     * @param offering the updated course offering
     * @return true if the update was successful
     */
    boolean update(CourseOffering offering);

    /**
     * Soft-deletes a course offering.
     * @param offeringId the offering ID
     * @param deletedBy user ID performing the deletion
     * @return true if the operation was successful
     */
    boolean softDelete(Long offeringId, Long deletedBy);

    /**
     * Permanently deletes a course offering.
     * @param offeringId the offering ID
     * @return true if the offering was deleted
     */
    boolean hardDelete(Long offeringId);

    /**
     * Atomically increments the enrolled student count.
     * @param offeringId the offering ID
     * @return true if the count was successfully incremented
     */
    boolean incrementEnrolledCount(Long offeringId);

    /**
     * Atomically decrements the enrolled student count.
     * @param offeringId the offering ID
     * @return true if the count was successfully decremented
     */
    boolean decrementEnrolledCount(Long offeringId);

    // ---------- Additional methods required by CourseServiceImpl ----------

    /**
     * Returns a list of offering IDs taught by the given instructor.
     * @param instructorUserId the instructor's user ID
     * @return list of offering IDs
     */
    List<Long> findOfferingIdsByInstructor(Long instructorUserId);

    /**
     * For a list of offering IDs, returns lightweight details by joining
     * with the courses table. Each row is an Object[] containing:
     * [offeringId, courseCode, courseTitle].
     *
     * @param offeringIds list of offering IDs to fetch
     * @return list of Object arrays with the offering details
     */
    List<Object[]> findByIdsWithCourseDetails(List<Long> offeringIds);

    /**
     * Returns all active course offerings with basic course info.
     * Each row is an Object[] containing:
     * [offeringId, courseCode, courseTitle].
     *
     * @return list of Object arrays with the active offering details
     */
    List<Object[]> findAllActiveWithCourseDetails();
    List<CourseOffering> findAllActive();

}