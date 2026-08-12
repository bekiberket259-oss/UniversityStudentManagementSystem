<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enroll in Course - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container {
            max-width: 1100px;
            margin: 30px auto;
        }
        .prereq-met { color: green; }
        .prereq-missing { color: red; }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/student/dashboard">
                <i class="bi bi-mortarboard-fill"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/student/dashboard">
                            <i class="bi bi-speedometer2"></i> Dashboard
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/student/courses">
                            <i class="bi bi-book"></i> My Courses
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right"></i> Logout
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-success text-white">
                <h4 class="mb-0"><i class="bi bi-plus-circle"></i> Enroll in a Course</h4>
            </div>
            <div class="card-body">
                <!-- Flash Messages – now with categories -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert" aria-live="polite">
                        <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="polite">
                        <i class="bi bi-exclamation-triangle"></i> 
                        <c:choose>
                            <c:when test="${errorType == 'PREREQUISITE_NOT_MET'}">
                                You have not completed the required prerequisite(s).
                            </c:when>
                            <c:when test="${errorType == 'SCHEDULE_CONFLICT'}">
                                This course conflicts with another course in your schedule.
                            </c:when>
                            <c:when test="${errorType == 'CREDIT_LIMIT_EXCEEDED'}">
                                Enrolling in this course would exceed your maximum credit load.
                            </c:when>
                            <c:when test="${errorType == 'REGISTRATION_CLOSED'}">
                                The enrollment period for this course has ended.
                            </c:when>
                            <c:when test="${errorType == 'FULL'}">
                                This course is already full.
                            </c:when>
                            <c:when test="${errorType == 'ALREADY_ENROLLED'}">
                                You are already enrolled in this course.
                            </c:when>
                            <c:when test="${errorType == 'BLOCKED'}">
                                Your account is currently not eligible for enrollment.
                            </c:when>
                            <c:otherwise>
                                <c:out value="${errorMessage}"/>
                            </c:otherwise>
                        </c:choose>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <p class="lead">Browse available course offerings and enroll yourself. Verify prerequisites and schedule compatibility before enrolling.</p>

                <c:choose>
                    <c:when test="${empty offerings}">
                        <div class="alert alert-info">
                            <i class="bi bi-info-circle"></i> No course offerings are currently available.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-bordered table-hover align-middle" aria-label="Available course offerings">
                                <caption class="visually-hidden">Course offerings list</caption>
                                <thead class="table-dark">
                                    <tr>
                                        <th scope="col">Course Code</th>
                                        <th scope="col">Title</th>
                                        <th scope="col">Schedule</th>
                                        <th scope="col">Credits</th>
                                        <th scope="col">Seats</th>
                                        <th scope="col">Prerequisites</th>
                                        <th scope="col" class="text-center">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${offerings}" var="off">
                                        <tr>
                                            <td><c:out value="${off.courseCode}"/></td>
                                            <td><c:out value="${off.courseTitle}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty off.schedule}">
                                                        <c:out value="${off.schedule}"/>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted">TBA</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td><c:out value="${off.credits}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${off.seatsAvailable > 0}">
                                                        <span class="badge bg-success"><c:out value="${off.seatsAvailable}"/></span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-danger">Full</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <c:if test="${not empty off.prerequisites}">
                                                    <c:forEach items="${off.prerequisites}" var="prereq">
                                                        <span class="${prereq.met ? 'prereq-met' : 'prereq-missing'}">
                                                            <c:out value="${prereq.code}"/>
                                                            <i class="bi ${prereq.met ? 'bi-check-circle-fill' : 'bi-x-circle-fill'}"></i>
                                                        </span><br/>
                                                    </c:forEach>
                                                </c:if>
                                                <c:if test="${empty off.prerequisites}">
                                                    <span class="text-muted">None</span>
                                                </c:if>
                                            </td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${off.alreadyEnrolled}">
                                                        <span class="badge bg-secondary">Already Enrolled</span>
                                                    </c:when>
                                                    <c:when test="${not off.canEnroll}">
                                                        <span class="badge bg-warning text-dark">Not Eligible</span>
                                                    </c:when>
                                                    <c:when test="${off.seatsAvailable > 0}">
                                                        <button type="button" class="btn btn-sm btn-outline-success enroll-btn"
                                                                data-offering-id="${off.id}"
                                                                data-course-code="${fn:escapeXml(off.courseCode)}"
                                                                data-course-title="${fn:escapeXml(off.courseTitle)}"
                                                                data-schedule="${fn:escapeXml(off.schedule)}"
                                                                data-credits="${off.credits}"
                                                                data-seats="${off.seatsAvailable}"
                                                                aria-label="Enroll in ${fn:escapeXml(off.courseCode)}">
                                                            <i class="bi bi-plus-circle"></i> Enroll
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <!-- Waitlist option if allowed -->
                                                        <c:if test="${off.waitlistAllowed}">
                                                            <button type="button" class="btn btn-sm btn-outline-info enroll-btn"
                                                                    data-offering-id="${off.id}"
                                                                    data-course-code="${fn:escapeXml(off.courseCode)}"
                                                                    data-course-title="${fn:escapeXml(off.courseTitle)}"
                                                                    data-schedule="${fn:escapeXml(off.schedule)}"
                                                                    data-credits="${off.credits}"
                                                                    data-seats="0"
                                                                    data-waitlist="true"
                                                                    aria-label="Join waitlist for ${fn:escapeXml(off.courseCode)}">
                                                                <i class="bi bi-clock-history"></i> Join Waitlist
                                                            </button>
                                                        </c:if>
                                                        <c:if test="${not off.waitlistAllowed}">
                                                            <button class="btn btn-sm btn-outline-secondary" disabled>
                                                                <i class="bi bi-x-circle"></i> Full
                                                            </button>
                                                        </c:if>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Enrollment / Waitlist Modal -->
    <div class="modal fade" id="enrollModal" tabindex="-1" aria-labelledby="enrollModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header bg-success text-white">
                    <h5 class="modal-title" id="enrollModalLabel">Confirm Enrollment</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <p>You are about to <strong id="modalActionText">enroll in</strong>:</p>
                    <p><strong id="modalCourseCode"></strong> – <span id="modalCourseTitle"></span></p>
                    <p class="text-muted small" id="modalSchedule"></p>
                    <p class="text-muted small">Credits: <span id="modalCredits"></span> | Seats remaining: <span id="modalSeats"></span></p>
                    <p class="text-muted small">By enrolling, you agree to the course policies and understand that enrollment is subject to seat availability and prerequisite validation.</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <form id="enrollForm" action="${pageContext.request.contextPath}/student/enroll" method="post">
                        <input type="hidden" name="offeringId" id="modalOfferingId">
                        <input type="hidden" name="waitlist" id="modalWaitlist">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <button type="submit" class="btn btn-success" id="confirmEnrollBtn">
                            <i class="bi bi-check-lg"></i> Confirm Enrollment
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- Footer -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- External enrollment script (move to /assets/js/student/enrollment.js later) -->
    <script>
        (function() {
            const enrollModal = document.getElementById('enrollModal');
            const modalOfferingId = document.getElementById('modalOfferingId');
            const modalWaitlist = document.getElementById('modalWaitlist');
            const modalCourseCode = document.getElementById('modalCourseCode');
            const modalCourseTitle = document.getElementById('modalCourseTitle');
            const modalSchedule = document.getElementById('modalSchedule');
            const modalCredits = document.getElementById('modalCredits');
            const modalSeats = document.getElementById('modalSeats');
            const modalActionText = document.getElementById('modalActionText');
            const enrollForm = document.getElementById('enrollForm');
            const confirmBtn = document.getElementById('confirmEnrollBtn');

            enrollModal.addEventListener('show.bs.modal', function (event) {
                const button = event.relatedTarget;
                const offeringId = button.getAttribute('data-offering-id');
                const courseCode = button.getAttribute('data-course-code');
                const courseTitle = button.getAttribute('data-course-title');
                const schedule = button.getAttribute('data-schedule') || 'Schedule not available';
                const credits = button.getAttribute('data-credits');
                const seats = button.getAttribute('data-seats');
                const isWaitlist = button.getAttribute('data-waitlist') === 'true';

                modalOfferingId.value = offeringId;
                modalWaitlist.value = isWaitlist ? 'true' : '';
                modalCourseCode.textContent = courseCode;
                modalCourseTitle.textContent = courseTitle;
                modalSchedule.textContent = schedule;
                modalCredits.textContent = credits;
                modalSeats.textContent = seats;

                if (isWaitlist) {
                    modalActionText.textContent = 'join the waitlist for';
                    confirmBtn.innerHTML = '<i class="bi bi-clock-history"></i> Join Waitlist';
                    confirmBtn.classList.remove('btn-success');
                    confirmBtn.classList.add('btn-info');
                } else {
                    modalActionText.textContent = 'enroll in';
                    confirmBtn.innerHTML = '<i class="bi bi-check-lg"></i> Confirm Enrollment';
                    confirmBtn.classList.remove('btn-info');
                    confirmBtn.classList.add('btn-success');
                }
            });

            enrollForm.addEventListener('submit', function(e) {
                confirmBtn.disabled = true;
                const spinner = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Processing...';
                confirmBtn.innerHTML = spinner;
            });
        })();
    </script>
</body>
</html>