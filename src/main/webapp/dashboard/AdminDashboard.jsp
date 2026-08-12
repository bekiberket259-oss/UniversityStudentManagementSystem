<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration – servlet must set these attributes --%>
<c:set var="currentPage" value="adminDashboard" scope="request"/>
<c:set var="pageTitle" value="Admin Dashboard" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<!-- ======================================================================= -->
<!--  ADMIN DASHBOARD CONTENT                                                 -->
<!-- ======================================================================= -->
<div class="container-fluid p-3 p-md-4">

    <!-- Welcome row with live clock -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h4 class="mb-1">
                <i class="fas fa-tachometer-alt me-2"></i>
                Welcome back, <c:out value="${sessionScope.user.fullName}" default="Administrator"/>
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
            <div class="btn-group">
                <button type="button" class="btn btn-dmu btn-sm dropdown-toggle" data-bs-toggle="dropdown" aria-expanded="false">
                    <i class="fas fa-download me-1"></i> Export
                </button>
                <ul class="dropdown-menu dropdown-menu-end">
                    <li><a class="dropdown-item" href="${ctx}/admin/dashboard/export/pdf"><i class="fas fa-file-pdf me-1"></i> PDF</a></li>
                    <li><a class="dropdown-item" href="${ctx}/admin/dashboard/export/excel"><i class="fas fa-file-excel me-1"></i> Excel</a></li>
                </ul>
            </div>
        </div>
    </div>

    <!-- ==================== KEY PERFORMANCE INDICATORS ==================== -->
    <div class="dashboard-grid mb-4">
        <!-- Total Students -->
        <div class="card card-stat" id="card-totalStudents">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Total Students</div>
                        <div class="stat-value" id="val-totalStudents"><c:out value="${totalStudents}" default="—"/></div>
                    </div>
                    <div class="stat-icon bg-primary bg-opacity-10 text-primary">
                        <i class="fas fa-user-graduate"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">
                    <span class="text-success" id="val-studentGrowth">
                        <i class="fas fa-arrow-up"></i> <c:out value="${studentGrowth}"/>%
                    </span> from last term
                </div>
            </div>
        </div>

        <!-- Active Courses -->
        <div class="card card-stat" id="card-activeCourses">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Active Courses</div>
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

        <!-- Total Enrollments -->
        <div class="card card-stat" id="card-totalEnrollments">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Total Enrollments</div>
                        <div class="stat-value" id="val-totalEnrollments"><c:out value="${totalEnrollments}" default="—"/></div>
                    </div>
                    <div class="stat-icon bg-warning bg-opacity-10 text-warning">
                        <i class="fas fa-user-check"></i>
                    </div>
                </div>
                <div class="small text-muted mt-2">Current semester</div>
            </div>
        </div>

        <!-- Pending Approvals -->
        <div class="card card-stat" id="card-pendingApprovals">
            <div class="card-body">
                <div class="d-flex justify-content-between align-items-start">
                    <div>
                        <div class="stat-label">Pending Approvals</div>
                        <div class="stat-value text-danger" id="val-pendingApprovals"><c:out value="${pendingApprovals}" default="0"/></div>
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

    <!-- ==================== SYSTEM HEALTH (permission‑aware) ==================== -->
    <c:if test="${sessionScope.user.hasPermission('VIEW_SYSTEM_HEALTH')}">
        <div class="row g-3 mb-4">
            <div class="col-12 col-lg-4">
                <div class="card h-100">
                    <div class="card-header">
                        <h6 class="mb-0"><i class="fas fa-heartbeat me-2"></i>System Health</h6>
                    </div>
                    <div class="card-body p-0">
                        <div class="list-group list-group-flush">
                            <div class="list-group-item d-flex justify-content-between align-items-center">
                                <span><i class="fas fa-database me-2 text-secondary"></i> Database</span>
                                <c:choose>
                                    <c:when test="${dbStatus eq 'UP'}">
                                        <span class="badge bg-success" id="badge-db">UP</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-danger" id="badge-db">DOWN</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <c:if test="${sessionScope.role eq 'SUPER_ADMIN'}">
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-memory me-2 text-secondary"></i> Cache (Redis)</span>
                                    <c:choose>
                                        <c:when test="${cacheStatus eq 'UP'}">
                                            <span class="badge bg-success" id="badge-cache">UP</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-warning text-dark" id="badge-cache">DEGRADED</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="list-group-item d-flex justify-content-between align-items-center">
                                    <span><i class="fas fa-network-wired me-2 text-secondary"></i> RMI Registry</span>
                                    <c:choose>
                                        <c:when test="${rmiStatus eq 'UP'}">
                                            <span class="badge bg-success" id="badge-rmi">UP</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-danger" id="badge-rmi">DOWN</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:if>
                            <c:if test="${sessionScope.role ne 'SUPER_ADMIN'}">
                                <div class="list-group-item text-muted small">
                                    <i class="fas fa-check-circle text-success me-1"></i> All services operational
                                </div>
                            </c:if>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Quick Actions -->
            <div class="col-12 col-lg-8">
                <div class="card h-100">
                    <div class="card-header">
                        <h6 class="mb-0"><i class="fas fa-bolt me-2"></i>Quick Actions</h6>
                    </div>
                    <div class="card-body">
                        <div class="row g-2">
                            <c:if test="${sessionScope.user.hasPermission('MANAGE_USERS')}">
                                <div class="col-6 col-md-4">
                                    <a href="${ctx}/admin/users" class="btn btn-dmu-outline w-100 py-3 text-center">
                                        <i class="fas fa-users fa-2x mb-2 d-block"></i> Manage Users
                                    </a>
                                </div>
                            </c:if>
                            <div class="col-6 col-md-4">
                                <a href="${ctx}/student/add" class="btn btn-dmu-outline w-100 py-3 text-center">
                                    <i class="fas fa-user-plus fa-2x mb-2 d-block"></i> Add Student
                                </a>
                            </div>
                            <div class="col-6 col-md-4">
                                <a href="${ctx}/course/add" class="btn btn-dmu-outline w-100 py-3 text-center">
                                    <i class="fas fa-plus-circle fa-2x mb-2 d-block"></i> Add Course
                                </a>
                            </div>
                            <div class="col-6 col-md-4">
                                <a href="${ctx}/admin/announcement" class="btn btn-dmu-outline w-100 py-3 text-center">
                                    <i class="fas fa-bullhorn fa-2x mb-2 d-block"></i> Announcement
                                </a>
                            </div>
                            <div class="col-6 col-md-4">
                                <a href="${ctx}/report" class="btn btn-dmu-outline w-100 py-3 text-center">
                                    <i class="fas fa-chart-bar fa-2x mb-2 d-block"></i> Reports
                                </a>
                            </div>
                            <c:if test="${sessionScope.user.hasPermission('VIEW_AUDIT_LOGS')}">
                                <div class="col-6 col-md-4">
                                    <a href="${ctx}/admin/auditLogs" class="btn btn-dmu-outline w-100 py-3 text-center">
                                        <i class="fas fa-history fa-2x mb-2 d-block"></i> Audit Logs
                                    </a>
                                </div>
                            </c:if>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </c:if>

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
                            data-fetch-url="${ctx}/api/dashboard/enrollment-trend"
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
                            data-fetch-url="${ctx}/api/dashboard/student-distribution"
                            aria-label="Student distribution chart">
                    </canvas>
                </div>
            </div>
        </div>
    </div>

    <!-- ==================== RECENT ACTIVITY ==================== -->
    <c:if test="${not empty recentActivities}">
        <div class="card mb-4">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0"><i class="fas fa-history me-2"></i>Recent Activity</h6>
                <a href="${ctx}/admin/auditLogs" class="btn btn-sm btn-link">View all</a>
            </div>
            <div class="card-body p-0">
                <div class="list-group list-group-flush">
                    <c:forEach var="activity" items="${recentActivities}">
                        <div class="list-group-item d-flex justify-content-between align-items-start">
                            <div class="d-flex">
                                <div class="me-3">
                                    <c:choose>
                                        <c:when test="${activity.severity eq 'HIGH'}">
                                            <i class="fas fa-exclamation-circle text-danger fa-lg"></i>
                                        </c:when>
                                        <c:when test="${activity.severity eq 'MEDIUM'}">
                                            <i class="fas fa-info-circle text-warning fa-lg"></i>
                                        </c:when>
                                        <c:otherwise>
                                            <i class="fas fa-check-circle text-success fa-lg"></i>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div>
                                    <strong><c:out value="${activity.actor}"/></strong>
                                    <span class="text-muted ms-1"><c:out value="${activity.action}"/></span>
                                    <small class="d-block text-muted">
                                        Module: <c:out value="${activity.module}"/>
                                    </small>
                                </div>
                            </div>
                            <div class="text-end">
                                <small class="text-muted d-block"><c:out value="${activity.relativeTime}"/></small>
                                <c:if test="${not empty activity.ipAddress}">
                                    <small class="text-muted">IP: <c:out value="${activity.ipAddress}"/></small>
                                </c:if>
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

<!-- Auto‑refresh logic (polling every 30 seconds) -->
<script>
    (function() {
        const ctx = '${ctx}'; // context path
        const adminUrl = ctx + '/api/admin/dashboard/status';

        // Update a text element if the value changed
        function updateText(id, newVal) {
            const el = document.getElementById(id);
            if (el && el.textContent !== String(newVal)) {
                el.textContent = newVal;
            }
        }

        // Update a badge (health status)
        function updateBadge(id, newVal) {
            const el = document.getElementById(id);
            if (!el) return;
            if (newVal === 'UP') {
                el.className = 'badge bg-success';
                el.textContent = 'UP';
            } else if (newVal === 'DEGRADED') {
                el.className = 'badge bg-warning text-dark';
                el.textContent = 'DEGRADED';
            } else {
                el.className = 'badge bg-danger';
                el.textContent = 'DOWN';
            }
        }

        async function refreshDashboard() {
            try {
                const resp = await DMU.apiFetch(adminUrl, { timeout: 10000 });
                if (!resp.ok) return;
                const data = await resp.json();

                // KPIs
                updateText('val-totalStudents', data.totalStudents);
                updateText('val-activeCourses', data.activeCourses);
                updateText('val-totalEnrollments', data.totalEnrollments);
                updateText('val-pendingApprovals', data.pendingApprovals);
                updateText('val-studentGrowth', data.studentGrowth + '%');

                // Health badges (only if user is SUPER_ADMIN)
                if (data.dbStatus) updateBadge('badge-db', data.dbStatus);
                if (data.cacheStatus) updateBadge('badge-cache', data.cacheStatus);
                if (data.rmiStatus) updateBadge('badge-rmi', data.rmiStatus);
            } catch (err) {
                // silently fail – the static data remains visible
            }
        }

        // Initial refresh after 30 seconds, then every 30s
        setTimeout(() => {
            setInterval(refreshDashboard, 30000);
            refreshDashboard(); // immediate first call
        }, 30000);
    })();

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