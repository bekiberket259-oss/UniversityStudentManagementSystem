<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Ensure context path is always available --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<%-- Page configuration --%>
<c:set var="currentPage" value="studentDashboard" scope="request"/>
<c:set var="pageTitle" value="Student Dashboard" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<!-- ======================================================================= -->
<!--  STUDENT DASHBOARD CONTENT                                                -->
<!-- ======================================================================= -->
<div class="container-fluid p-3 p-md-4">

    <!-- Welcome row with live clock -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="mb-1">
                <i class="fas fa-user-graduate me-2"></i>
                Welcome back, <c:out value="${sessionScope.user.fullName}" default="Student"/>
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
            <!-- Notification icon – links to the inbox -->
            <a href="${ctx}/notification/inbox"
               class="btn btn-outline-dmu btn-sm position-relative"
               title="Notifications">
                <i class="fas fa-bell"></i>
                <span id="notificationCount"
                      class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger d-none"
                      aria-live="polite">0</span>
            </a>
        </div>
    </div>

    <!-- ==================== KEY PERFORMANCE INDICATORS ==================== -->
    <div class="dashboard-grid mb-4">
        <!-- My GPA -->
        <div class="card card-stat" id="card-gpa">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">My GPA</div>
                        <div class="stat-value" id="val-gpa"><c:out value="${studentGpa}" default="—"/></div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="fas fa-star"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">Cumulative</div>
            </div>
        </div>

        <!-- Enrolled Courses -->
        <div class="card card-stat" id="card-enrolledCourses">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Enrolled Courses</div>
                        <div class="stat-value" id="val-enrolledCourses"><c:out value="${enrolledCourses}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-success bg-opacity-10 text-success">
                        <i class="fas fa-book"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">This semester</div>
            </div>
        </div>

        <!-- Attendance Rate -->
        <div class="card card-stat" id="card-attendance">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Attendance Rate</div>
                        <div class="stat-value" id="val-attendance"><c:out value="${attendanceRate}" default="—"/>%</div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                        <i class="fas fa-calendar-check"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">Overall</div>
            </div>
        </div>

        <!-- Upcoming Exams (optional) -->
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
    </div>

    <!-- ==================== QUICK ACTIONS + RECENT GRADES ==================== -->
    <div class="row g-3 mb-4">
        <!-- Recent Grades -->
        <div class="col-12 col-lg-7">
            <div class="card h-100">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-star me-2"></i>Recent Grades</h6>
                    <a href="<c:url value='/grade/report'/>" class="btn btn-sm btn-link">View all</a>
                </div>
                <div class="card-body p-0">
                    <div class="list-group list-group-flush">
                        <c:if test="${not empty recentGrades}">
                            <c:forEach var="grade" items="${recentGrades}">
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <div>
                                        <i class="fas fa-check-circle text-success me-2"></i>
                                        <strong><c:out value="${grade.courseCode}"/></strong>
                                        <small class="text-muted ms-2"><c:out value="${grade.courseTitle}"/></small>
                                    </div>
                                    <span class="badge bg-primary"><c:out value="${grade.grade}"/></span>
                                </div>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty recentGrades}">
                            <div class="list-group-item text-muted text-center py-4">
                                <i class="fas fa-star-half-alt fa-2x mb-2"></i>
                                <p class="mb-0">No grades posted yet</p>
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
                            <a href="<c:url value='/profile/view'/>"
                               class="btn btn-dmu w-100 py-3 text-center">
                                <i class="fas fa-id-card fa-2x mb-2 d-block"></i> My Profile
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="<c:url value='/enrollment/list'/>"
                               class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-book-open fa-2x mb-2 d-block"></i> My Courses
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="<c:url value='/grade/report'/>"
                               class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-star fa-2x mb-2 d-block"></i> View Grades
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="<c:url value='/attendance/report'/>"
                               class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-chart-bar fa-2x mb-2 d-block"></i> Attendance
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== CHARTS ==================== -->
    <div class="row g-3 mb-4">
        <!-- GPA Trend -->
        <div class="col-12 col-lg-7">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-chart-line me-2"></i>GPA Trend</h6>
                    <button class="btn btn-sm btn-outline-secondary"
                            onclick="DMU.Charts.exportPNG('gpaChart')" title="Download PNG">
                        <i class="fas fa-download"></i>
                    </button>
                </div>
                <div class="card-body chart-container">
                    <div class="chart-skeleton" id="gpaSkeleton"></div>
                    <canvas id="gpaChart"
                            data-chart-type="line"
                            data-title="GPA over Semesters"
                            data-fetch-url="<c:url value='/api/student/gpa-trend'/>"
                            data-background-colors='["rgba(0,51,102,0.7)"]'
                            data-border-colors='["#003366"]'
                            aria-label="GPA trend chart">
                    </canvas>
                </div>
            </div>
        </div>

        <!-- Attendance Overview -->
        <div class="col-12 col-lg-5">
            <div class="card">
                <div class="card-header">
                    <h6 class="mb-0"><i class="fas fa-chart-pie me-2"></i>Attendance Overview</h6>
                </div>
                <div class="card-body chart-container">
                    <div class="chart-skeleton" id="attendanceSkeleton"></div>
                    <canvas id="attendanceChart"
                            data-chart-type="doughnut"
                            data-title="My Attendance"
                            data-fetch-url="<c:url value='/api/student/attendance-overview'/>"
                            aria-label="Attendance overview chart">
                    </canvas>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== NOTIFICATIONS ==================== -->
    <c:if test="${not empty notifications}">
        <div class="card mb-4">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0"><i class="fas fa-bell me-2"></i>Notifications</h6>
                <a href="<c:url value='/notification/inbox'/>" class="btn btn-sm btn-link">View all</a>
            </div>
            <div class="card-body p-0">
                <div class="list-group list-group-flush">
                    <c:forEach var="n" items="${notifications}">
                        <div class="list-group-item">
                            <div class="d-flex justify-content-between">
                                <small class="text-muted"><c:out value="${n.date}"/></small>
                                <c:if test="${n.urgent}">
                                    <span class="badge bg-danger">Important</span>
                                </c:if>
                            </div>
                            <p class="mb-0"><c:out value="${n.message}"/></p>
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

    // Auto‑refresh student KPIs every 60 seconds
    (function() {
        const ctx = '${ctx}';
        const statusUrl = ctx + '/api/student/dashboard/status';

        async function refresh() {
            // Subtle loading state on KPI values
            document.querySelectorAll('.stat-value').forEach(el => el.classList.add('opacity-50'));

            try {
                const resp = await DMU.apiFetch(statusUrl, { timeout: 10000 });
                if (!resp.ok) throw new Error('Network response was not ok');
                const data = await resp.json();

                document.getElementById('val-gpa').textContent = data.gpa;
                document.getElementById('val-enrolledCourses').textContent = data.enrolledCourses;
                document.getElementById('val-attendance').textContent = data.attendanceRate + '%';

                const examsEl = document.getElementById('val-upcomingExams');
                if (examsEl && data.upcomingExams !== undefined) {
                    examsEl.textContent = data.upcomingExams;
                }
            } catch (err) {
                console.warn('Dashboard refresh failed', err);
            } finally {
                document.querySelectorAll('.stat-value').forEach(el => el.classList.remove('opacity-50'));
            }
        }

        // First refresh after 30s, then every 60s
        setTimeout(() => {
            refresh();
            setInterval(refresh, 60000);
        }, 30000);
    })();
</script>