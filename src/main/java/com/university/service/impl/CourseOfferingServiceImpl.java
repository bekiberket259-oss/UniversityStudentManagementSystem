package com.university.service.impl;

import com.university.dao.CourseOfferingDAO;
import com.university.dao.CourseDAO;
import com.university.dao.SemesterDAO;
import com.university.dao.impl.CourseOfferingDAOImpl;
import com.university.dao.impl.CourseDAOImpl;
import com.university.dao.impl.SemesterDAOImpl;
import com.university.model.Course;
import com.university.model.CourseOffering;
import com.university.model.Semester;
import com.university.service.CourseOfferingService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseOfferingServiceImpl implements CourseOfferingService {

    private final CourseOfferingDAO offeringDAO;
    private final CourseDAO courseDAO;
    private final SemesterDAO semesterDAO;   // assuming you have a Semester model/DAO; if not, skip it

    public CourseOfferingServiceImpl() {
        this.offeringDAO = new CourseOfferingDAOImpl();
        this.courseDAO = new CourseDAOImpl();
        this.semesterDAO = new SemesterDAOImpl();
    }

    public CourseOfferingServiceImpl(CourseOfferingDAO offeringDAO, CourseDAO courseDAO, SemesterDAO semesterDAO) {
        this.offeringDAO = offeringDAO;
        this.courseDAO = courseDAO;
        this.semesterDAO = semesterDAO;
    }

    @Override
    public List<CourseOffering> getAllActiveOfferings() {
        List<CourseOffering> offerings = offeringDAO.findAllActive();
        enrich(offerings);
        return offerings;
    }

    @Override
    public List<CourseOffering> getOfferingsByInstructor(Long instructorUserId) {
        List<CourseOffering> offerings = offeringDAO.findByInstructor(instructorUserId, 1, Integer.MAX_VALUE);
        enrich(offerings);
        return offerings;
    }

    @Override
    public Optional<CourseOffering> getOfferingById(Long offeringId) {
        Optional<CourseOffering> opt = offeringDAO.findById(offeringId);
        opt.ifPresent(this::enrich);
        return opt;
    }

    // ---------- Helper: populate transient display fields ----------
    private void enrich(List<CourseOffering> offerings) {
        for (CourseOffering offering : offerings) {
            enrich(offering);
        }
    }

    private void enrich(CourseOffering offering) {
        if (offering.getCourseId() != null) {
            Optional<Course> course = courseDAO.findById(offering.getCourseId());
            if (course.isPresent()) {
                offering.setCourseCode(course.get().getCode());
                offering.setCourseTitle(course.get().getTitle());
            }
        }
        if (offering.getSemesterId() != null) {
            // If you have a SemesterDAO, use it; otherwise omit or set a placeholder
            Optional<Semester> semester = semesterDAO.findById(offering.getSemesterId());
            if (semester.isPresent()) {
                offering.setSemesterName(semester.get().getName());
            }
        }
    }
}