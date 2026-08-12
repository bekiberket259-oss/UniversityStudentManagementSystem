<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<%-- ==========================================================================
   DMU Student Portal – Enterprise Sidebar
   ==========================================================================
   Designed for role‑based / permission‑based menu display.
   In production, replace the static role blocks with a MenuService that
   fetches menu items from the database and checks permissions.
--%>

<aside class="sidebar" id="sidebar" aria-label="Main navigation">

    <!-- ==================== USER PROFILE ==================== -->
    <div class="sidebar-user text-center p-3 border-bottom">
        <c:choose>
            <c:when test="${not empty sessionScope.user.photoPath}">
                <img src="${ctx}/uploads/profile/${sessionScope.user.photoPath}" alt="Profile photo" class="rounded-circle mb-2" width="70" height="70" style="object-fit: cover;">
            </c:when>
            <c:otherwise>
                <i class="fas fa-user-circle fa-3x text-muted mb-2"></i>
            </c:otherwise>
        </c:choose>
        <h6 class="mb-0"><c:out value="${sessionScope.user.fullName}"/></h6>
        <small class="text-muted"><c:out value="${sessionScope.role}"/></small>
    </div>

    <!-- ==================== QUICK SEARCH ==================== -->
    <div class="px-3 py-2">
        <form class="search-form" action="${ctx}/search" method="get" onsubmit="return false;">
            <div class="input-group input-group-sm">
                <span class="input-group-text bg-transparent border-end-0"><i class="fas fa-search text-muted"></i></span>
                <input type="search" class="form-control border-start-0" placeholder="Quick search..." aria-label="Search" name="q" autocomplete="off">
            </div>
        </form>
    </div>

    <!-- ==================== NAVIGATION ==================== -->
    <nav class="nav flex-column px-2 pt-2">

        <!-- Dashboard (always visible) -->
        <a class="nav-link ${currentPage == 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard"
           <c:if test="${currentPage == 'dashboard'}">aria-current="page"</c:if>>
            <i class="fas fa-tachometer-alt me-2"></i> Dashboard
        </a>

        <!-- ----------------------------------------------------------------- -->
        <!--  ROLE‑BASED MENUS  (replace with MenuService in production)       -->
        <!-- ----------------------------------------------------------------- -->

        <c:if test="${sessionScope.role eq 'ADMIN'}">
            <hr class="my-2">
            <div class="nav-group">
                <a class="nav-link d-flex justify-content-between align-items-center"
                   data-bs-toggle="collapse" href="#adminMenu" role="button" aria-expanded="true" aria-controls="adminMenu">
                    <span><i class="fas fa-cogs me-2"></i> Administration</span>
                    <i class="fas fa-chevron-down small"></i>
                </a>
                <div class="collapse show" id="adminMenu">
                    <a class="nav-link ps-4 ${currentPage == 'adminUsers' ? 'active' : ''}" href="${ctx}/admin/users"
                       <c:if test="${currentPage == 'adminUsers'}">aria-current="page"</c:if>>
                        <i class="fas fa-users me-2"></i> Manage Users
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'adminRoles' ? 'active' : ''}" href="${ctx}/admin/roles">
                        <i class="fas fa-user-tag me-2"></i> Roles
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'adminAudit' ? 'active' : ''}" href="${ctx}/admin/auditLogs">
                        <i class="fas fa-history me-2"></i> Audit Logs
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'adminCampuses' ? 'active' : ''}" href="${ctx}/admin/campuses">
                        <i class="fas fa-building me-2"></i> Campuses
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'adminAnnouncement' ? 'active' : ''}" href="${ctx}/admin/announcement">
                        <i class="fas fa-bullhorn me-2"></i> Announcement
                    </a>
                </div>
            </div>
        </c:if>

        <c:if test="${sessionScope.role eq 'REGISTRAR'}">
            <hr class="my-2">
            <div class="nav-group">
                <a class="nav-link d-flex justify-content-between align-items-center"
                   data-bs-toggle="collapse" href="#registrarMenu" role="button" aria-expanded="true">
                    <span><i class="fas fa-clipboard-list me-2"></i> Registrar</span>
                    <i class="fas fa-chevron-down small"></i>
                </a>
                <div class="collapse show" id="registrarMenu">
                    <a class="nav-link ps-4 ${currentPage == 'studentAdd' ? 'active' : ''}" href="${ctx}/student/add">
                        <i class="fas fa-user-plus me-2"></i> Add Student
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'studentList' ? 'active' : ''}" href="${ctx}/student/list">
                        <i class="fas fa-list me-2"></i> Student List
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'enrollmentEnroll' ? 'active' : ''}" href="${ctx}/enrollment/enroll">
                        <i class="fas fa-user-check me-2"></i> Enroll Student
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'transcript' ? 'active' : ''}" href="${ctx}/transcript/list">
                        <i class="fas fa-file-alt me-2"></i> Transcripts
                    </a>
                </div>
            </div>
        </c:if>

        <c:if test="${sessionScope.role eq 'INSTRUCTOR'}">
            <hr class="my-2">
            <div class="nav-group">
                <a class="nav-link d-flex justify-content-between align-items-center"
                   data-bs-toggle="collapse" href="#instructorMenu" role="button" aria-expanded="true">
                    <span><i class="fas fa-chalkboard-teacher me-2"></i> Teaching</span>
                    <i class="fas fa-chevron-down small"></i>
                </a>
                <div class="collapse show" id="instructorMenu">
                    <a class="nav-link ps-4 ${currentPage == 'courseList' ? 'active' : ''}" href="${ctx}/course/list">
                        <i class="fas fa-book me-2"></i> My Courses
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'gradeEnter' ? 'active' : ''}" href="${ctx}/grade/enter">
                        <i class="fas fa-star me-2"></i> Enter Grades
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'attendanceMark' ? 'active' : ''}" href="${ctx}/attendance/mark">
                        <i class="fas fa-calendar-check me-2"></i> Attendance
                    </a>
                </div>
            </div>
        </c:if>

        <c:if test="${sessionScope.role eq 'STUDENT'}">
            <hr class="my-2">
            <div class="nav-group">
                <a class="nav-link d-flex justify-content-between align-items-center"
                   data-bs-toggle="collapse" href="#studentMenu" role="button" aria-expanded="true">
                    <span><i class="fas fa-user-graduate me-2"></i> Student</span>
                    <i class="fas fa-chevron-down small"></i>
                </a>
                <div class="collapse show" id="studentMenu">
                    <a class="nav-link ps-4 ${currentPage == 'profile' ? 'active' : ''}" href="${ctx}/profile/view">
                        <i class="fas fa-id-card me-2"></i> My Profile
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'enrollmentHistory' ? 'active' : ''}" href="${ctx}/enrollment/list">
                        <i class="fas fa-book-open me-2"></i> My Courses
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'gradeReport' ? 'active' : ''}" href="${ctx}/grade/report">
                        <i class="fas fa-star me-2"></i> Grades
                    </a>
                    <a class="nav-link ps-4 ${currentPage == 'attendanceReport' ? 'active' : ''}" href="${ctx}/attendance/report">
                        <i class="fas fa-chart-bar me-2"></i> Attendance
                    </a>
                </div>
            </div>
        </c:if>

        <!-- Common links (all roles) -->
        <hr class="my-2">
        <a class="nav-link ${currentPage == 'notifications' ? 'active' : ''}" href="${ctx}/notification/inbox"
           <c:if test="${currentPage == 'notifications'}">aria-current="page"</c:if>>
            <i class="fas fa-bell me-2"></i> Notifications
            <c:if test="${unreadCount > 0}">
                <span class="badge bg-danger ms-auto"><c:out value="${unreadCount}"/></span>
            </c:if>
        </a>
        <a class="nav-link ${currentPage == 'changePassword' ? 'active' : ''}" href="${ctx}/profile/changePassword">
            <i class="fas fa-key me-2"></i> Change Password
        </a>

        <!-- Logout (POST) -->
        <form action="${ctx}/logout" method="post" class="px-2 mt-2">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <button type="submit" class="btn btn-outline-danger btn-sm w-100">
                <i class="fas fa-sign-out-alt me-1"></i> Logout
            </button>
        </form>
    </nav>
</aside>

<%-- Backdrop for mobile sidebar --%>
<div class="sidebar-backdrop d-lg-none" id="sidebarBackdrop"></div>