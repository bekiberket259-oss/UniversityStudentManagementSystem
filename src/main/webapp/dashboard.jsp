<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration – set before including header --%>
<c:set var="currentPage" value="dashboard" scope="request"/>
<c:set var="pageTitle" value="Dashboard" scope="request"/>
<c:set var="breadcrumb" value="${[{label: 'Dashboard', url: ''}]}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<!-- ======================================================================= -->
<!--  DASHBOARD CONTENT                                                       -->
<!-- ======================================================================= -->
<div class="container-fluid p-3 p-md-4">

    <!-- Welcome row with live clock -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="mb-1">
                Welcome back, <c:out value="${sessionScope.user.fullName}" default="User"/>
            </h4>
            <p class="text-muted mb-0">
                <i class="far fa-calendar-alt me-1"></i>
                <span id="currentDate"></span>
                <span class="ms-3 d-none d-md-inline">
                    <i class="far fa-clock me-1"></i> <span id="currentTime"></span>
                </span>
            </p>
        </div>
        <div>
            <a href="${ctx}/profile/view" class="btn btn-outline-dmu btn-sm">
                <i class="fas fa-user-cog me-1"></i> My Profile
            </a>
        </div>
    </div>

    <!-- ==================== ROLE‑BASED STATISTICS ==================== -->
    <c:choose>
        <%-- ADMIN DASHBOARD --%>
        <c:when test="${sessionScope.role eq 'ADMIN'}">
            <!-- Key Performance Indicator Cards -->
            <div class="dashboard-grid mb-4">
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <div class="stat-label">Total Students</div>
                                <div class="stat-value"><c:out value="${totalStudents}" default="—"/></div>
                            </div>
                            <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                                <i class="fas fa-user-graduate"></i>
                            </div>
                        </div>
                        <div class="small text-muted mt-2">
                            <span class="text-success"><i class="fas fa-arrow-up"></i> <c:out value="${studentGrowth}"/>%</span> from last term
                        </div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <div class="stat-label">Active Courses</div>
                                <div class="stat-value"><c:out value="${activeCourses}" default="—"/></div>
                            </div>
                            <div class="stat-icon bg-success bg-opacity-10 text-success">
                                <i class="fas fa-book"></i>
                            </div>
                        </div>
                        <div class="small text-muted mt-2">Across <c:out value="${totalDepartments}"/> departments</div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <div class="stat-label">Total Enrollments</div>
                                <div class="stat-value"><c:out value="${totalEnrollments}" default="—"/></div>
                            </div>
                            <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                                <i class="fas fa-user-check"></i>
                            </div>
                        </div>
                        <div class="small text-muted mt-2">Current semester</div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="d-flex justify-content-between align-items-start">
                            <div>
                                <div class="stat-label">Pending Approvals</div>
                                <div class="stat-value text-danger"><c:out value="${pendingApprovals}" default="0"/></div>
                            </div>
                            <div class="stat-icon bg-danger bg-opacity-10 text-danger">
                                <i class="fas fa-hourglass-half"></i>
                            </div>
                        </div>
                        <div class="small text-muted mt-2">
                            <a href="${ctx}/admin/workflow" class="text-decoration-none">View requests</a>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Charts Row (lazy loaded) -->
            <div class="row g-3 mb-4">
                <div class="col-12 col-lg-7">
                    <div class="card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h6 class="mb-0"><i class="fas fa-chart-line me-2"></i>Enrollment Trend</h6>
                            <div class="chart-actions">
                                <button class="btn btn-sm btn-outline-secondary" onclick="DMU.Charts.exportPNG('enrollmentChart')" title="Download PNG"><i class="fas fa-download"></i></button>
                            </div>
                        </div>
                        <div class="card-body chart-container">
                            <div class="chart-skeleton" id="enrollmentSkeleton"></div>
                            <canvas id="enrollmentChart"
                                    data-chart-type="line"
                                    data-title="Enrollments"
                                    data-fetch-url="${ctx}/api/dashboard/enrollment-trend"
                                    data-background-colors='["rgba(0,51,102,0.7)"]'
                                    data-border-colors='["#003366"]'
                                    aria-label="Enrollment trend chart">
                            </canvas>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-lg-5">
                    <div class="card">
                        <div class="card-header">
                            <h6 class="mb-0"><i class="fas fa-chart-pie me-2"></i>Student Distribution</h6>
                        </div>
                        <div class="card-body chart-container">
                            <div class="chart-skeleton" id="distributionSkeleton"></div>
                            <canvas id="deptChart"
                                    data-chart-type="doughnut"
                                    data-title="By Department"
                                    data-fetch-url="${ctx}/api/dashboard/student-distribution"
                                    aria-label="Student distribution chart">
                            </canvas>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Recent Activity -->
            <div class="card mb-4">
                <div class="card-header">
                    <h6 class="mb-0"><i class="fas fa-history me-2"></i>Recent Activity</h6>
                </div>
                <div class="card-body p-0">
                    <div class="list-group list-group-flush">
                        <c:if test="${not empty recentActivities}">
                            <c:forEach var="activity" items="${recentActivities}">
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <div>
                                        <i class="fas fa-circle text-success me-2 small"></i>
                                        <c:out value="${activity.description}"/>
                                    </div>
                                    <small class="text-muted"><c:out value="${activity.time}"/></small>
                                </div>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty recentActivities}">
                            <div class="list-group-item text-muted text-center py-4">
                                <i class="fas fa-inbox fa-2x mb-2"></i>
                                <p class="mb-0">No recent activity</p>
                            </div>
                        </c:if>
                    </div>
                </div>
            </div>
        </c:when>

        <%-- REGISTRAR DASHBOARD --%>
        <c:when test="${sessionScope.role eq 'REGISTRAR'}">
            <div class="dashboard-grid mb-4">
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Registered Students</div>
                        <div class="stat-value"><c:out value="${totalStudents}" default="—"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Pending Enrollments</div>
                        <div class="stat-value text-warning"><c:out value="${pendingEnrollments}" default="0"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Courses Offered</div>
                        <div class="stat-value"><c:out value="${activeCourses}" default="—"/></div>
                    </div>
                </div>
            </div>

            <!-- Quick Actions -->
            <div class="card mb-4">
                <div class="card-header">
                    <h6 class="mb-0"><i class="fas fa-bolt me-2"></i>Quick Actions</h6>
                </div>
                <div class="card-body">
                    <div class="row g-2">
                        <div class="col-6 col-md-3">
                            <a href="${ctx}/student/add" class="btn btn-dmu-outline w-100 py-3">
                                <i class="fas fa-user-plus fa-2x mb-2 d-block"></i> Add Student
                            </a>
                        </div>
                        <div class="col-6 col-md-3">
                            <a href="${ctx}/enrollment/enroll" class="btn btn-dmu-outline w-100 py-3">
                                <i class="fas fa-user-check fa-2x mb-2 d-block"></i> Enroll
                            </a>
                        </div>
                        <div class="col-6 col-md-3">
                            <a href="${ctx}/transcript/list" class="btn btn-dmu-outline w-100 py-3">
                                <i class="fas fa-file-alt fa-2x mb-2 d-block"></i> Transcripts
                            </a>
                        </div>
                        <div class="col-6 col-md-3">
                            <a href="${ctx}/report" class="btn btn-dmu-outline w-100 py-3">
                                <i class="fas fa-chart-bar fa-2x mb-2 d-block"></i> Reports
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </c:when>

        <%-- INSTRUCTOR DASHBOARD --%>
        <c:when test="${sessionScope.role eq 'INSTRUCTOR'}">
            <div class="dashboard-grid mb-4">
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">My Courses</div>
                        <div class="stat-value"><c:out value="${myCoursesCount}" default="0"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Total Students</div>
                        <div class="stat-value"><c:out value="${myStudentsCount}" default="0"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Pending Grades</div>
                        <div class="stat-value text-warning"><c:out value="${pendingGrades}" default="0"/></div>
                    </div>
                </div>
            </div>

            <!-- Upcoming Classes / Grade Entry -->
            <div class="row g-3">
                <div class="col-12 col-lg-6">
                    <div class="card">
                        <div class="card-header">
                            <h6 class="mb-0"><i class="fas fa-calendar-alt me-2"></i>Today's Schedule</h6>
                        </div>
                        <div class="card-body p-0">
                            <div class="list-group list-group-flush">
                                <c:if test="${not empty schedule}">
                                    <c:forEach var="item" items="${schedule}">
                                        <div class="list-group-item d-flex justify-content-between align-items-center">
                                            <span><i class="far fa-clock me-2"></i><c:out value="${item.time}"/></span>
                                            <span><c:out value="${item.courseCode}"/> – <c:out value="${item.room}"/></span>
                                        </div>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${empty schedule}">
                                    <div class="list-group-item text-muted text-center py-4">No classes scheduled</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-lg-6">
                    <div class="card">
                        <div class="card-header">
                            <h6 class="mb-0"><i class="fas fa-star me-2"></i>Grade Entry</h6>
                        </div>
                        <div class="card-body">
                            <p class="text-muted mb-3">Quickly enter grades for your active courses.</p>
                            <a href="${ctx}/grade/enter" class="btn btn-dmu w-100">
                                <i class="fas fa-pen me-1"></i> Enter Grades
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </c:when>

        <%-- STUDENT DASHBOARD --%>
        <c:when test="${sessionScope.role eq 'STUDENT'}">
            <div class="dashboard-grid mb-4">
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">My GPA</div>
                        <div class="stat-value"><c:out value="${studentGpa}" default="—"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Enrolled Courses</div>
                        <div class="stat-value"><c:out value="${enrolledCourses}" default="0"/></div>
                    </div>
                </div>
                <div class="card card-stat">
                    <div class="card-body">
                        <div class="stat-label">Attendance</div>
                        <div class="stat-value"><c:out value="${attendancePercent}" default="0"/>%</div>
                    </div>
                </div>
            </div>

            <!-- Recent Grades & Notifications -->
            <div class="row g-3">
                <div class="col-12 col-lg-6">
                    <div class="card">
                        <div class="card-header">
                            <h6 class="mb-0"><i class="fas fa-star me-2"></i>Recent Grades</h6>
                        </div>
                        <div class="card-body p-0">
                            <div class="list-group list-group-flush">
                                <c:if test="${not empty recentGrades}">
                                    <c:forEach var="g" items="${recentGrades}">
                                        <div class="list-group-item d-flex justify-content-between">
                                            <span><c:out value="${g.courseCode}"/></span>
                                            <span class="badge bg-primary"><c:out value="${g.grade}"/></span>
                                        </div>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${empty recentGrades}">
                                    <div class="list-group-item text-muted text-center py-4">No grades yet</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-lg-6">
                    <div class="card">
                        <div class="card-header">
                            <h6 class="mb-0"><i class="fas fa-bell me-2"></i>Notifications</h6>
                        </div>
                        <div class="card-body p-0">
                            <div class="list-group list-group-flush">
                                <c:if test="${not empty notifications}">
                                    <c:forEach var="n" items="${notifications}">
                                        <div class="list-group-item">
                                            <small class="text-muted"><c:out value="${n.date}"/></small><br>
                                            <c:out value="${n.message}"/>
                                        </div>
                                    </c:forEach>
                                </c:if>
                                <c:if test="${empty notifications}">
                                    <div class="list-group-item text-muted text-center py-4">No new notifications</div>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </c:when>

        <%-- FALLBACK – no role --%>
        <c:otherwise>
            <div class="alert alert-info">
                <i class="fas fa-info-circle me-2"></i> Please log in to access your dashboard.
            </div>
        </c:otherwise>
    </c:choose>

    <!-- ==================== SYSTEM STATUS (generic, non‑revealing) ==================== -->
    <div class="card mb-3">
        <div class="card-body py-2 text-center text-muted small">
            <span><span class="status-indicator status-up"></span> System Operational</span>
            <span class="ms-3 d-none d-md-inline">
                <i class="fas fa-shield-alt text-success me-1"></i> Secure Connection
            </span>
            <span class="ms-3 d-none d-md-inline">
                <i class="fas fa-clock me-1"></i> Last backup: <c:out value="${lastBackupTime}" default="N/A"/>
            </span>
        </div>
    </div>
</div><!-- /container-fluid -->

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<!-- Chart.js libraries (loaded only on dashboard pages) -->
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
</script>

<!-- Additional CSS for chart skeletons (if not already in custom.css) -->
<style>
    .chart-skeleton {
        position: absolute;
        top: 0; left: 0; width: 100%; height: 100%;
        background: linear-gradient(90deg, var(--surface-secondary, #f0f0f0) 25%, var(--surface, #e0e0e0) 50%, var(--surface-secondary, #f0f0f0) 75%);
        background-size: 200% 100%;
        animation: shimmer 1.5s infinite;
        border-radius: 0.5rem;
    }
    @keyframes shimmer {
        0% { background-position: -200% 0; }
        100% { background-position: 200% 0; }
    }
    canvas[data-chart-type] {
        position: relative;
        z-index: 1;
    }
</style>