<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration – servlet must set these attributes --%>
<c:set var="currentPage" value="instructorDashboard" scope="request"/>
<c:set var="pageTitle" value="Instructor Dashboard" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<!-- ======================================================================= -->
<!--  INSTRUCTOR DASHBOARD CONTENT                                            -->
<!-- ======================================================================= -->
<div class="container-fluid p-3 p-md-4">

    <!-- Welcome row with live clock -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="mb-1">
                <i class="fas fa-chalkboard-teacher me-2"></i>
                Welcome back, <c:out value="${sessionScope.user.fullName}" default="Instructor"/>
            </h4>
            <p class="text-muted mb-0">
                <i class="far fa-calendar-alt me-1"></i>
                <span id="currentDate"></span>
                <span class="ms-3 d-none d-md-inline">
                    <i class="far fa-clock me-1"></i> <span id="currentTime"></span>
                </span>
            </p>
        </div>
        <div class="d-flex align-items-center gap-2">
            <!-- Notification indicator (placeholder) -->
            <button class="btn btn-outline-dmu btn-sm position-relative" title="Notifications">
                <i class="fas fa-bell"></i>
                <span id="notificationCount" class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger d-none">0</span>
            </button>
        </div>
    </div>

    <!-- ==================== KEY PERFORMANCE INDICATORS ==================== -->
    <div class="dashboard-grid mb-4">
        <!-- My Courses -->
        <div class="card card-stat" id="card-myCourses">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">My Courses</div>
                        <div class="stat-value" id="val-myCourses"><c:out value="${myCoursesCount}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="fas fa-book"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    Active courses this semester
                </div>
            </div>
        </div>

        <!-- Total Students -->
        <div class="card card-stat" id="card-totalStudents">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Total Students</div>
                        <div class="stat-value" id="val-totalStudents"><c:out value="${myStudentsCount}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-success bg-opacity-10 text-success">
                        <i class="fas fa-user-graduate"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    Across all your courses
                </div>
            </div>
        </div>

        <!-- Pending Grades -->
        <div class="card card-stat" id="card-pendingGrades">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Pending Grades</div>
                        <div class="stat-value text-warning" id="val-pendingGrades"><c:out value="${pendingGrades}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                        <i class="fas fa-star-half-alt"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    <a href="${ctx}/grade/enter" class="text-decoration-none">Enter grades now</a>
                </div>
            </div>
        </div>

        <!-- Attendance Rate -->
        <div class="card card-stat" id="card-attendanceRate">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Attendance Rate</div>
                        <div class="stat-value" id="val-attendanceRate"><c:out value="${attendanceRate}" default="—"/>%</div>
                    </div>
                    <div class="stat-icon bg-info bg-opacity-10 text-info">
                        <i class="fas fa-calendar-check"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    Average across courses
                </div>
            </div>
        </div>

        <!-- Additional KPIs (optional, displayed if set) -->
        <c:if test="${not empty assignmentsPending}">
            <div class="card card-stat" id="card-assignmentsPending">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Assignments Pending</div>
                            <div class="stat-value" id="val-assignmentsPending"><c:out value="${assignmentsPending}"/></div>
                        </div>
                        <div class="stat-icon bg-secondary bg-opacity-10 text-secondary">
                            <i class="fas fa-tasks"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Needs review</div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty upcomingExams}">
            <div class="card card-stat" id="card-upcomingExams">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Upcoming Exams</div>
                            <div class="stat-value" id="val-upcomingExams"><c:out value="${upcomingExams}"/></div>
                        </div>
                        <div class="stat-icon bg-danger bg-opacity-10 text-danger">
                            <i class="fas fa-pen-square"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Within 7 days</div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty averageClassGrade}">
            <div class="card card-stat" id="card-averageClassGrade">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Average Class Grade</div>
                            <div class="stat-value" id="val-averageClassGrade"><c:out value="${averageClassGrade}"/></div>
                        </div>
                        <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                            <i class="fas fa-chart-line"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Overall</div>
                </div>
            </div>
        </c:if>
    </div>

    <!-- ==================== QUICK ACTIONS + TODAY'S SCHEDULE ==================== -->
    <div class="row g-3 mb-4">
        <!-- Today's Schedule -->
        <div class="col-12 col-lg-7">
            <div class="card h-100">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-calendar-alt me-2"></i>Today's Schedule</h6>
                    <a href="${ctx}/course/list" class="btn btn-sm btn-link">View All</a>
                </div>
                <div class="card-body p-0">
                    <div class="list-group list-group-flush">
                        <c:if test="${not empty schedule}">
                            <c:forEach var="item" items="${schedule}">
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <div>
                                        <i class="far fa-clock me-2 text-secondary"></i>
                                        <span class="fw-semibold"><c:out value="${item.courseCode}"/></span>
                                        <small class="text-muted ms-2"><c:out value="${item.courseTitle}"/></small>
                                    </div>
                                    <div class="text-end">
                                        <span class="badge bg-light text-dark"><c:out value="${item.time}"/></span>
                                        <small class="d-block text-muted"><c:out value="${item.room}"/></small>
                                        <c:if test="${item.currentClass}">
                                            <a href="${ctx}/attendance/mark?courseOfferingId=${item.courseOfferingId}" class="btn btn-success btn-sm mt-1">
                                                <i class="fas fa-check-circle"></i> Start Attendance
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty schedule}">
                            <div class="list-group-item text-muted text-center py-4">
                                <i class="fas fa-calendar-times fa-2x mb-2"></i>
                                <p class="mb-0">No classes scheduled for today</p>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>

        <!-- Quick Actions -->
        <div class="col-12 col-lg-5">
            <div class="card h-100">
                <div class="card-header">
                    <h6 class="mb-0"><i class="fas fa-bolt me-2"></i>Quick Actions</h6>
                </div>
                <div class="card-body">
                    <div class="row g-2">
                        <div class="col-6">
                            <a href="${ctx}/grade/enter" class="btn btn-dmu w-100 py-3 text-center">
                                <i class="fas fa-star fa-2x mb-2 d-block"></i> Enter Grades
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="${ctx}/attendance/mark" class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-calendar-check fa-2x mb-2 d-block"></i> Mark Attendance
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="${ctx}/course/list" class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-list fa-2x mb-2 d-block"></i> View Courses
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="${ctx}/report" class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-chart-bar fa-2x mb-2 d-block"></i> Reports
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== CHARTS ==================== -->
    <div class="row g-3 mb-4">
        <!-- Course Performance -->
        <div class="col-12 col-lg-7">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-chart-bar me-2"></i>Course Performance</h6>
                    <button class="btn btn-sm btn-outline-secondary"
                            onclick="DMU.Charts.exportPNG('performanceChart')" title="Download PNG">
                        <i class="fas fa-download"></i>
                    </button>
                </div>
                <div class="card-body chart-container">
                    <div class="chart-skeleton" id="performanceSkeleton"></div>
                    <canvas id="performanceChart"
                            data-chart-type="bar"
                            data-title="Average Grade by Course"
                            data-fetch-url="${ctx}/api/instructor/course-performance"
                            aria-label="Course performance chart">
                    </canvas>
                </div>
            </div>
        </div>

        <!-- Attendance Overview (dynamic fetch) -->
        <div class="col-12 col-lg-5">
            <div class="card">
                <div class="card-header">
                    <h6 class="mb-0"><i class="fas fa-chart-pie me-2"></i>Attendance Overview</h6>
                </div>
                <div class="card-body chart-container">
                    <div class="chart-skeleton" id="attendanceSkeleton"></div>
                    <canvas id="attendanceChart"
                            data-chart-type="doughnut"
                            data-title="Overall Attendance"
                            data-fetch-url="${ctx}/api/instructor/attendance-overview"
                            aria-label="Attendance overview chart">
                    </canvas>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== RECENT GRADE SUBMISSIONS ==================== -->
    <c:if test="${not empty recentGrades}">
        <div class="card mb-4">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0"><i class="fas fa-history me-2"></i>Recent Grade Submissions</h6>
                <a href="${ctx}/grade/list" class="btn btn-sm btn-link">View all</a>
            </div>
            <div class="card-body p-0">
                <div class="list-group list-group-flush">
                    <c:forEach var="grade" items="${recentGrades}">
                        <div class="list-group-item d-flex justify-content-between align-items-center">
                            <div>
                                <i class="fas fa-check-circle text-success me-2"></i>
                                <strong><c:out value="${grade.courseCode}"/></strong>
                                <small class="text-muted ms-2"><c:out value="${grade.studentName}"/></small>
                            </div>
                            <div class="text-end">
                                <span class="badge bg-primary"><c:out value="${grade.grade}"/></span>
                                <c:if test="${not empty grade.status}">
                                    <span class="badge ms-1 ${grade.status eq 'APPROVED' ? 'bg-success' : (grade.status eq 'SUBMITTED' ? 'bg-warning text-dark' : 'bg-secondary')}">
                                        <c:out value="${grade.status}"/>
                                    </span>
                                </c:if>
                                <small class="d-block text-muted"><c:out value="${grade.submittedAt}"/></small>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </c:if>

</div><!-- /container-fluid -->

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<!-- Chart.js & Dashboard Charts -->
<script src="${ctx}/js/chart.min.js" defer></script>
<script src="${ctx}/js/dashboard-charts.js" defer></script>

<script>
    // Live clock
    function updateClock() {
        const now = new Date();
        document.getElementById('currentDate').textContent = now.toLocaleDateString('en-US', {
            weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
        });
        document.getElementById('currentTime').textContent = now.toLocaleTimeString('en-US', {
            hour: '2-digit', minute: '2-digit', second: '2-digit'
        });
    }
    document.addEventListener('DOMContentLoaded', () => {
        updateClock();
        setInterval(updateClock, 1000);
    });

    // Auto‑refresh instructor KPIs every 60 seconds (optional)
    (function() {
        const ctx = '${ctx}';
        const statusUrl = ctx + '/api/instructor/dashboard/status';

        async function refresh() {
            try {
                const resp = await DMU.apiFetch(statusUrl, { timeout: 10000 });
                if (!resp.ok) return;
                const data = await resp.json();
                document.getElementById('val-myCourses').textContent = data.myCourses;
                document.getElementById('val-totalStudents').textContent = data.totalStudents;
                document.getElementById('val-pendingGrades').textContent = data.pendingGrades;
                document.getElementById('val-attendanceRate').textContent = data.attendanceRate + '%';
                // update optional KPIs if present
                if (data.assignmentsPending !== undefined) {
                    document.getElementById('val-assignmentsPending').textContent = data.assignmentsPending;
                }
                if (data.upcomingExams !== undefined) {
                    document.getElementById('val-upcomingExams').textContent = data.upcomingExams;
                }
                if (data.averageClassGrade !== undefined) {
                    document.getElementById('val-averageClassGrade').textContent = data.averageClassGrade;
                }
            } catch (e) { /* silently ignore */ }
        }

        // Poll every 60 seconds
        setInterval(refresh, 60000);
    })();
</script>