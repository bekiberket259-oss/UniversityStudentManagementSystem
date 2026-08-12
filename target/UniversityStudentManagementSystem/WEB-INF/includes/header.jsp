<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<%-- Ensure context path is available --%>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<!DOCTYPE html>
<html lang="${sessionScope.language ne null ? sessionScope.language : 'en'}" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    <meta name="session-timeout" content="${sessionScope.maxInactiveInterval / 60}">

    <!-- Content Security Policy (allow Bootstrap CDN for styles and scripts) -->
    <meta http-equiv="Content-Security-Policy"
          content="default-src 'self';
                   style-src 'self' https://cdn.jsdelivr.net;
                   script-src 'self' https://cdn.jsdelivr.net;
                   img-src 'self' data:;
                   font-src 'self';">

    <!-- CSRF token for AJAX (read by main.js) -->
    <meta name="_csrf" content="${sessionScope.csrfToken}">
    <meta name="_csrf_header" content="X-CSRF-TOKEN">

    <!-- PWA / mobile meta -->
    <link rel="manifest" href="${ctx}/manifest.json">
    <meta name="theme-color" content="#0d6efd">
    <meta name="apple-mobile-web-app-capable" content="yes">
    <meta name="apple-mobile-web-app-status-bar-style" content="default">
    <meta name="apple-mobile-web-app-title" content="UniManage">
    <link rel="apple-touch-icon" href="${ctx}/assets/icons/icon-180x180.png">

    <!-- Dynamic page title -->
    <title>
        <c:out value="${not empty pageTitle ? 'DMU Portal – '.concat(pageTitle) : 'DMU Student Portal'}"/>
    </title>

    <!-- Favicon -->
    <link rel="icon" href="${ctx}/images/favicon.ico">

    <!-- Preload critical assets -->
    <link rel="preload" href="${ctx}/css/bootstrap.min.css" as="style">
    <link rel="preload" href="${ctx}/js/bootstrap.bundle.min.js" as="script">

    <!-- Stylesheets -->
    <link href="${ctx}/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/all.min.css" rel="stylesheet">        <!-- Font Awesome -->
    <link href="${ctx}/css/custom.css" rel="stylesheet">
    <link href="${ctx}/css/responsive.css" rel="stylesheet">
    <link href="${ctx}/themes/university/theme.css" rel="stylesheet">
    <link href="${ctx}/themes/dark/theme.css" rel="stylesheet">
</head>

<body data-context-path="${ctx}"
      data-authenticated="${not empty sessionScope.user ? 'true' : 'false'}"
      data-role="${sessionScope.role}">

<!-- Skip to main content (accessibility) -->
<a href="#mainContent" class="visually-hidden-focusable">Skip to main content</a>

<!-- ============================ NAVBAR ============================ -->
<nav class="navbar navbar-expand-lg navbar-dmu sticky-top">
    <div class="container-fluid">
        <a class="navbar-brand" href="${ctx}/dashboard">
            <i class="fas fa-university me-2"></i>DMU Portal
        </a>

        <button class="navbar-toggler" type="button" data-bs-toggle="collapse"
                data-bs-target="#mainNav" aria-controls="mainNav"
                aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                <!-- Dashboard (always active by default) -->
                <li class="nav-item">
                    <a class="nav-link ${currentPage == 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard">
                        <i class="fas fa-tachometer-alt"></i> Dashboard
                    </a>
                </li>

                <!-- Role‑specific menu items -->
                <c:choose>
                    <c:when test="${sessionScope.role eq 'ADMIN'}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle ${fn:startsWith(currentPage, 'admin') ? 'active' : ''}"
                               href="#" role="button" data-bs-toggle="dropdown"
                               aria-expanded="false">
                                <i class="fas fa-cogs"></i> Administration
                            </a>
                            <ul class="dropdown-menu">
                                <li><a class="dropdown-item" href="${ctx}/admin/users"><i class="fas fa-users"></i> Manage Users</a></li>
                                <li><a class="dropdown-item" href="${ctx}/admin/roles"><i class="fas fa-user-tag"></i> Roles</a></li>
                                <li><a class="dropdown-item" href="${ctx}/admin/auditLogs"><i class="fas fa-history"></i> Audit Logs</a></li>
                                <li><hr class="dropdown-divider"></li>
                                <li><a class="dropdown-item" href="${ctx}/admin/campuses"><i class="fas fa-building"></i> Campuses</a></li>
                                <li><a class="dropdown-item" href="${ctx}/admin/announcement"><i class="fas fa-bullhorn"></i> Send Announcement</a></li>
                            </ul>
                        </li>
                    </c:when>
                    <c:when test="${sessionScope.role eq 'REGISTRAR'}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle ${fn:startsWith(currentPage, 'registrar') ? 'active' : ''}"
                               href="#" role="button" data-bs-toggle="dropdown"
                               aria-expanded="false">
                                <i class="fas fa-clipboard-list"></i> Registrar
                            </a>
                            <ul class="dropdown-menu">
                                <li><a class="dropdown-item" href="${ctx}/student/add"><i class="fas fa-user-plus"></i> Add Student</a></li>
                                <li><a class="dropdown-item" href="${ctx}/student/list"><i class="fas fa-list"></i> Student List</a></li>
                                <li><a class="dropdown-item" href="${ctx}/enrollment/enroll"><i class="fas fa-user-check"></i> Enroll</a></li>
                                <li><a class="dropdown-item" href="${ctx}/transcript"><i class="fas fa-file-alt"></i> Transcripts</a></li>
                            </ul>
                        </li>
                    </c:when>
                    <c:when test="${sessionScope.role eq 'INSTRUCTOR'}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle ${fn:startsWith(currentPage, 'instructor') ? 'active' : ''}"
                               href="#" role="button" data-bs-toggle="dropdown"
                               aria-expanded="false">
                                <i class="fas fa-chalkboard-teacher"></i> Teaching
                            </a>
                            <ul class="dropdown-menu">
                                <li><a class="dropdown-item" href="${ctx}/course/list"><i class="fas fa-book"></i> My Courses</a></li>
                                <li><a class="dropdown-item" href="${ctx}/grade/enter"><i class="fas fa-star"></i> Enter Grades</a></li>
                                <li><a class="dropdown-item" href="${ctx}/attendance/mark"><i class="fas fa-calendar-check"></i> Attendance</a></li>
                            </ul>
                        </li>
                    </c:when>
                    <c:when test="${sessionScope.role eq 'STUDENT'}">
                        <li class="nav-item">
                            <a class="nav-link ${currentPage == 'profile' ? 'active' : ''}" href="${ctx}/student/view/${sessionScope.user.id}">
                                <i class="fas fa-user-graduate"></i> My Profile
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${currentPage == 'courses' ? 'active' : ''}" href="${ctx}/enrollment/list">
                                <i class="fas fa-book-open"></i> My Courses
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link ${currentPage == 'grades' ? 'active' : ''}" href="${ctx}/grade/report">
                                <i class="fas fa-star"></i> Grades
                            </a>
                        </li>
                    </c:when>
                </c:choose>

                <!-- Notifications (all roles) -->
                <c:if test="${not empty sessionScope.user}">
                    <li class="nav-item">
                        <a class="nav-link ${currentPage == 'notifications' ? 'active' : ''}" href="${ctx}/notification/inbox">
                            <i class="fas fa-bell"></i> Notifications
                            <span id="notificationBadge" class="badge bg-danger ms-1 d-none"
                                  aria-live="polite" aria-label="Unread notifications">0</span>
                        </a>
                    </li>
                </c:if>
            </ul>

            <!-- Right‑side user menu -->
            <ul class="navbar-nav ms-auto">
                <c:choose>
                    <c:when test="${not empty sessionScope.user}">
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle" href="#" role="button"
                               data-bs-toggle="dropdown" aria-expanded="false">
                                <c:choose>
                                    <c:when test="${not empty sessionScope.user.photoPath}">
                                        <img src="${ctx}/uploads/profile/${sessionScope.user.photoPath}" alt="Avatar" class="avatar me-1">
                                    </c:when>
                                    <c:otherwise>
                                        <i class="fas fa-user-circle me-1"></i>
                                    </c:otherwise>
                                </c:choose>
                                <c:out value="${sessionScope.user.username}"/>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end">
                                <li><a class="dropdown-item" href="${ctx}/profile/view"><i class="fas fa-id-card"></i> My Profile</a></li>
                                <!-- FIXED: use hyphenated URL to match servlet mapping -->
                                <li><a class="dropdown-item" href="${ctx}/profile/change-password"><i class="fas fa-key"></i> Change Password</a></li>
                                <!-- FIXED: use hyphenated URL to match servlet mapping -->
                                <li><a class="dropdown-item" href="${ctx}/profile/setup-2fa"><i class="fas fa-shield-alt"></i> 2FA Setup</a></li>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <form action="${ctx}/logout" method="post" class="d-grid px-2">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <button type="submit" class="btn btn-outline-danger btn-sm">
                                            <i class="fas fa-sign-out-alt"></i> Logout
                                        </button>
                                    </form>
                                </li>
                            </ul>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item">
                            <a class="nav-link" href="${ctx}/login">
                                <i class="fas fa-sign-in-alt"></i> Login
                            </a>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>

<!-- ============================ GLOBAL MESSAGES (from session) ============================ -->
<c:if test="${not empty sessionScope.message}">
    <div class="alert alert-success alert-dismissible fade show m-3" role="alert">
        <i class="fas fa-check-circle"></i> <c:out value="${sessionScope.message}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
    <c:remove var="message" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.error}">
    <div class="alert alert-danger alert-dismissible fade show m-3" role="alert">
        <i class="fas fa-exclamation-circle"></i> <c:out value="${sessionScope.error}"/>
        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
    </div>
    <c:remove var="error" scope="session"/>
</c:if>

<!-- ============================ SIDEBAR + MAIN CONTENT LAYOUT ============================ -->
<div class="d-flex">
    <!-- Sidebar (hidden on mobile, visible on desktop via responsive.css) -->
    <aside class="sidebar">
        <nav class="nav flex-column px-2">
            <!-- Repeat key navigation links for quick access -->
            <a class="nav-link ${currentPage == 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard">
                <i class="fas fa-tachometer-alt me-2"></i> Dashboard
            </a>

            <c:if test="${sessionScope.role eq 'ADMIN'}">
                <a class="nav-link ${currentPage == 'admin' ? 'active' : ''}" href="${ctx}/admin/users">
                    <i class="fas fa-users me-2"></i> Users
                </a>
                <a class="nav-link" href="${ctx}/admin/auditLogs">
                    <i class="fas fa-history me-2"></i> Audit Logs
                </a>
            </c:if>

            <c:if test="${sessionScope.role eq 'REGISTRAR'}">
                <a class="nav-link ${currentPage == 'student' ? 'active' : ''}" href="${ctx}/student/list">
                    <i class="fas fa-list me-2"></i> Students
                </a>
                <a class="nav-link" href="${ctx}/enrollment/enroll">
                    <i class="fas fa-user-check me-2"></i> Enroll
                </a>
            </c:if>

            <c:if test="${sessionScope.role eq 'INSTRUCTOR'}">
                <a class="nav-link ${currentPage == 'course' ? 'active' : ''}" href="${ctx}/course/list">
                    <i class="fas fa-book me-2"></i> Courses
                </a>
                <a class="nav-link" href="${ctx}/grade/enter">
                    <i class="fas fa-star me-2"></i> Grades
                </a>
            </c:if>

            <c:if test="${sessionScope.role eq 'STUDENT'}">
                <a class="nav-link ${currentPage == 'profile' ? 'active' : ''}" href="${ctx}/student/view/${sessionScope.user.id}">
                    <i class="fas fa-user-graduate me-2"></i> Profile
                </a>
                <a class="nav-link" href="${ctx}/grade/report">
                    <i class="fas fa-star me-2"></i> Grades
                </a>
            </c:if>
        </nav>
    </aside>

    <!-- Backdrop for mobile sidebar (dismiss when clicking outside) -->
    <div class="sidebar-backdrop"></div>

    <!-- Main content area -->
    <main id="mainContent" class="main-content flex-grow-1 p-3 p-md-4">
        <!-- Optional breadcrumb slot – individual pages can override -->
        <c:if test="${not empty breadcrumb}">
            <nav aria-label="breadcrumb" class="mb-3">
                <ol class="breadcrumb">
                    <c:forEach var="item" items="${breadcrumb}">
                        <c:choose>
                            <c:when test="${not empty item.url}">
                                <li class="breadcrumb-item"><a href="${item.url}">${item.label}</a></li>
                            </c:when>
                            <c:otherwise>
                                <li class="breadcrumb-item active" aria-current="page">${item.label}</li>
                            </c:otherwise>
                        </c:choose>
                    </c:forEach>
                </ol>
            </nav>
        </c:if>