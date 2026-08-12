<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration – servlet must set these attributes --%>
<c:set var="currentPage" value="registrarDashboard" scope="request"/>
<c:set var="pageTitle" value="Registrar Dashboard" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<!-- ======================================================================= -->
<!--  REGISTRAR DASHBOARD CONTENT                                             -->
<!-- ======================================================================= -->
<div class="container-fluid p-3 p-md-4">

    <!-- Welcome row with live clock -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="mb-1">
                <i class="fas fa-clipboard-list me-2"></i>
                Welcome back, <c:out value="${sessionScope.user.fullName}" default="Registrar"/>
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
            <button class="btn btn-outline-dmu btn-sm position-relative" title="Notifications">
                <i class="fas fa-bell"></i>
                <span id="notificationCount" class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger d-none">0</span>
            </button>
        </div>
    </div>

    <!-- ==================== KEY PERFORMANCE INDICATORS ==================== -->
    <div class="dashboard-grid mb-4">
        <!-- Total Registered Students -->
        <div class="card card-stat" id="card-totalStudents">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Registered Students</div>
                        <div class="stat-value" id="val-totalStudents"><c:out value="${totalStudents}" default="—"/></div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="fas fa-user-graduate"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    <span id="val-studentGrowth">
                        <c:choose>
                            <c:when test="${studentGrowth != null}">
                                <span class="text-success"><i class="fas fa-arrow-up"></i> <c:out value="${studentGrowth}"/>%</span> from last term
                            </c:when>
                            <c:otherwise>
                                <span class="text-muted">—</span>
                            </c:otherwise>
                        </c:choose>
                    </span>
                </div>
            </div>
        </div>

        <!-- Pending Enrollments -->
        <div class="card card-stat" id="card-pendingEnrollments">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Pending Enrollments</div>
                        <div class="stat-value text-warning" id="val-pendingEnrollments"><c:out value="${pendingEnrollments}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                        <i class="fas fa-hourglass-half"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    <a href="${ctx}/enrollment/enroll" class="text-decoration-none">Process now</a>
                </div>
            </div>
        </div>

        <!-- Active Courses Offered -->
        <div class="card card-stat" id="card-activeCourses">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Courses Offered</div>
                        <div class="stat-value" id="val-activeCourses"><c:out value="${activeCourses}" default="—"/></div>
                    </div>
                    <div class="stat-icon bg-success bg-opacity-10 text-success">
                        <i class="fas fa-book"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    Across <span id="val-totalDepartments"><c:out value="${totalDepartments}"/></span> departments
                </div>
            </div>
        </div>

        <!-- Transcripts Generated -->
        <div class="card card-stat" id="card-transcriptsGenerated">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Transcripts Generated</div>
                        <div class="stat-value" id="val-transcriptsGenerated"><c:out value="${transcriptsGenerated}" default="0"/></div>
                    </div>
                    <div class="stat-icon bg-info bg-opacity-10 text-info">
                        <i class="fas fa-file-alt"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    This academic year
                </div>
            </div>
        </div>

        <!-- Additional Registrar KPIs (if provided) -->
        <c:if test="${not empty pendingTranscriptRequests}">
            <div class="card card-stat" id="card-pendingTranscripts">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Pending Transcript Requests</div>
                            <div class="stat-value text-warning" id="val-pendingTranscriptRequests"><c:out value="${pendingTranscriptRequests}"/></div>
                        </div>
                        <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                            <i class="fas fa-file-export"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Needs processing</div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty graduatingStudents}">
            <div class="card card-stat" id="card-graduatingStudents">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Graduating Students</div>
                            <div class="stat-value" id="val-graduatingStudents"><c:out value="${graduatingStudents}"/></div>
                        </div>
                        <div class="stat-icon bg-success bg-opacity-10 text-success">
                            <i class="fas fa-graduation-cap"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">This academic year</div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty registrationCompletionRate}">
            <div class="card card-stat" id="card-registrationRate">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Registration Completion</div>
                            <div class="stat-value" id="val-registrationRate"><c:out value="${registrationCompletionRate}"/>%</div>
                        </div>
                        <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                            <i class="fas fa-check-double"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Of active students</div>
                </div>
            </div>
        </c:if>

        <c:if test="${not empty studentsWithHolds}">
            <div class="card card-stat" id="card-studentsWithHolds">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start">
                        <div>
                            <div class="stat-label">Students with Holds</div>
                            <div class="stat-value text-danger" id="val-studentsWithHolds"><c:out value="${studentsWithHolds}"/></div>
                        </div>
                        <div class="stat-icon bg-danger bg-opacity-10 text-danger">
                            <i class="fas fa-user-times"></i>
                        </div>
                    </div>
                    <div class="small text-muted mt-2">Registration blocked</div>
                </div>
            </div>
        </c:if>
    </div>

    <!-- ==================== QUICK ACTIONS + RECENT ENROLLMENTS ==================== -->
    <div class="row g-3 mb-4">
        <!-- Recent Enrollments -->
        <div class="col-12 col-lg-7">
            <div class="card h-100">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-user-check me-2"></i>Recent Enrollments</h6>
                    <a href="${ctx}/enrollment/list" class="btn btn-sm btn-link">View all</a>
                </div>
                <div class="card-body p-0">
                    <div class="list-group list-group-flush">
                        <c:if test="${not empty recentEnrollments}">
                            <c:forEach var="enr" items="${recentEnrollments}">
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <div>
                                        <i class="fas fa-user-plus text-success me-2"></i>
                                        <strong><c:out value="${enr.studentName}"/></strong>
                                        <small class="text-muted ms-2">enrolled in <c:out value="${enr.courseCode}"/></small>
                                    </div>
                                    <small class="text-muted"><c:out value="${enr.enrollmentDate}"/></small>
                                </div>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty recentEnrollments}">
                            <div class="list-group-item text-muted text-center py-4">
                                <i class="fas fa-inbox fa-2x mb-2"></i>
                                <p class="mb-0">No recent enrollment activity</p>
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
                            <a href="${ctx}/student/add" class="btn btn-dmu w-100 py-3 text-center">
                                <i class="fas fa-user-plus fa-2x mb-2 d-block"></i> Add Student
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="${ctx}/enrollment/enroll" class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-user-check fa-2x mb-2 d-block"></i> Enroll Student
                            </a>
                        </div>
                        <div class="col-6">
                            <a href="${ctx}/transcript/list" class="btn btn-dmu-outline w-100 py-3 text-center">
                                <i class="fas fa-file-alt fa-2x mb-2 d-block"></i> Transcripts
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
        <!-- Enrollment Trend -->
        <div class="col-12 col-lg-7">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-chart-line me-2"></i>Enrollment Trend</h6>
                    <button class="btn btn-sm btn-outline-secondary"
                            onclick="DMU.Charts.exportPNG('enrollmentChart')" title="Download PNG">
                        <i class="fas fa-download"></i>
                    </button>
                </div>
                <div class="card-body chart-container">
                    <div class="chart-skeleton" id="enrollmentSkeleton"></div>
                    <canvas id="enrollmentChart"
                            data-chart-type="line"
                            data-title="Enrollments"
                            data-fetch-url="${ctx}/api/registrar/enrollment-trend"
                            data-background-colors='["rgba(0,51,102,0.7)"]'
                            data-border-colors='["#003366"]'
                            aria-label="Enrollment trend chart">
                    </canvas>
                </div>
            </div>
        </div>

        <!-- Student Distribution -->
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
                            data-fetch-url="${ctx}/api/registrar/student-distribution"
                            aria-label="Student distribution chart">
                    </canvas>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== RECENT TRANSCRIPT REQUESTS ==================== -->
    <c:if test="${not empty recentTranscriptRequests}">
        <div class="card mb-4">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0"><i class="fas fa-file-alt me-2"></i>Recent Transcript Requests</h6>
                <a href="${ctx}/transcript/list" class="btn btn-sm btn-link">View all</a>
            </div>
            <div class="card-body p-0">
                <div class="list-group list-group-flush">
                    <c:forEach var="req" items="${recentTranscriptRequests}">
                        <div class="list-group-item d-flex justify-content-between align-items-center">
                            <div>
                                <i class="fas fa-file-pdf text-danger me-2"></i>
                                <strong><c:out value="${req.studentName}"/></strong>
                                <small class="text-muted ms-2"><c:out value="${req.program}"/></small>
                            </div>
                            <div class="text-end">
                                <%-- Dynamic badge based on transcript status --%>
                                <c:set var="badgeClass" value="bg-secondary"/>
                                <c:choose>
                                    <c:when test="${req.status eq 'COMPLETED'}">
                                        <c:set var="badgeClass" value="bg-success"/>
                                    </c:when>
                                    <c:when test="${req.status eq 'PENDING'}">
                                        <c:set var="badgeClass" value="bg-warning text-dark"/>
                                    </c:when>
                                    <c:when test="${req.status eq 'PROCESSING'}">
                                        <c:set var="badgeClass" value="bg-info text-dark"/>
                                    </c:when>
                                    <c:when test="${req.status eq 'REJECTED'}">
                                        <c:set var="badgeClass" value="bg-danger"/>
                                    </c:when>
                                    <c:when test="${req.status eq 'FAILED'}">
                                        <c:set var="badgeClass" value="bg-dark"/>
                                    </c:when>
                                </c:choose>
                                <span class="badge ${badgeClass}"><c:out value="${req.status}"/></span>
                                <small class="d-block text-muted"><c:out value="${req.requestDate}"/></small>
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

    // Auto‑refresh registrar KPIs every 60 seconds
    (function() {
        const ctx = '${ctx}';
        const statusUrl = ctx + '/api/registrar/dashboard/status';

        async function refresh() {
            // Show a subtle loading indicator on the KPI cards (optional)
            document.querySelectorAll('.stat-value').forEach(el => el.classList.add('opacity-50'));

            try {
                const resp = await DMU.apiFetch(statusUrl, { timeout: 10000 });
                if (!resp.ok) throw new Error('Network response was not ok');
                const data = await resp.json();

                // Update main KPIs
                document.getElementById('val-totalStudents').textContent = data.totalStudents;
                document.getElementById('val-pendingEnrollments').textContent = data.pendingEnrollments;
                document.getElementById('val-activeCourses').textContent = data.activeCourses;
                document.getElementById('val-transcriptsGenerated').textContent = data.transcriptsGenerated;

                // Update growth indicator (null‑safe)
                const growthEl = document.getElementById('val-studentGrowth');
                if (data.studentGrowth !== null && data.studentGrowth !== undefined) {
                    growthEl.innerHTML = '<span class="text-success"><i class="fas fa-arrow-up"></i> ' + data.studentGrowth + '%</span> from last term';
                } else {
                    growthEl.innerHTML = '<span class="text-muted">—</span>';
                }

                // Update optional KPIs if present
                if (data.pendingTranscriptRequests !== undefined) {
                    const el = document.getElementById('val-pendingTranscriptRequests');
                    if (el) el.textContent = data.pendingTranscriptRequests;
                }
                if (data.graduatingStudents !== undefined) {
                    const el = document.getElementById('val-graduatingStudents');
                    if (el) el.textContent = data.graduatingStudents;
                }
                if (data.registrationCompletionRate !== undefined) {
                    const el = document.getElementById('val-registrationRate');
                    if (el) el.textContent = data.registrationCompletionRate + '%';
                }
                if (data.studentsWithHolds !== undefined) {
                    const el = document.getElementById('val-studentsWithHolds');
                    if (el) el.textContent = data.studentsWithHolds;
                }
            } catch (err) {
                console.warn('Dashboard refresh failed', err);
                // Keep stale data visible – no disruptive error message
            } finally {
                document.querySelectorAll('.stat-value').forEach(el => el.classList.remove('opacity-50'));
            }
        }

        // Poll every 60 seconds (immediately first time after 30s delay to allow charts to load)
        setTimeout(() => {
            refresh();
            setInterval(refresh, 60000);
        }, 30000);
    })();
</script>