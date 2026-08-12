<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ page import="java.util.UUID" %>
<%
    // Prevent caching
    response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);

    // Generate a unique error reference ID for support
    String errorId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    request.setAttribute("errorId", errorId);

    // Retrieve the HTTP status code (set by the container)
    Object statusObj = request.getAttribute("jakarta.servlet.error.status_code");
    int statusCode = 0;
    if (statusObj != null) {
        statusCode = Integer.parseInt(statusObj.toString());
    }
    request.setAttribute("statusCode", statusCode);

    // Detect session timeout (if the session was invalidated)
    boolean sessionExpired = request.getSession(false) == null && request.getRequestedSessionId() != null;
    request.setAttribute("sessionExpired", sessionExpired);
%>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <meta http-equiv="Content-Security-Policy"
          content="default-src 'self'; style-src 'self'; script-src 'self'; img-src 'self' data:; font-src 'self';">
    <title>Error – DMU Student Portal</title>

    <link href="${ctx}/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/all.min.css" rel="stylesheet">
    <link href="${ctx}/themes/university/theme.css" rel="stylesheet">

    <style>
        :root {
            --dmu-blue: #003366;
            --dmu-gold: #C8963E;
            --dmu-blue-rgb: 0, 51, 102;
        }

        body {
            background: linear-gradient(
                            rgba(var(--dmu-blue-rgb), 0.75),
                            rgba(var(--dmu-blue-rgb), 0.85)
                        ),
                        url('${ctx}/images/dmu-campus.webp') center / cover no-repeat scroll;  /* <-- scroll for mobile perf */
            min-height: 100dvh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            color: #333;
            transition: background 0.3s, color 0.3s;
        }

        .auth-card {
            max-width: 560px;
            width: 100%;
            background: rgba(255, 255, 255, 0.9);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid rgba(255, 255, 255, 0.4);
            border-radius: 1.5rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
            animation: fadeInUp 0.6s ease;
        }

        @keyframes fadeInUp {
            from { opacity: 0; transform: translateY(30px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .auth-card .card-header {
            background: linear-gradient(135deg, var(--dmu-blue), #002244);
            color: #fff;
            border-radius: 1.5rem 1.5rem 0 0;
            padding: 1.5rem;
            text-align: center;
        }

        .university-logo {
            width: 70px;
            height: 70px;
            background: rgba(255,255,255,0.2);
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 0.5rem auto;
            border: 2px solid var(--dmu-gold);
        }

        .university-logo img { width: 50px; height: 50px; object-fit: contain; }
        .university-logo i { font-size: 2rem; color: var(--dmu-gold); }

        .error-code {
            font-size: 3.5rem;
            font-weight: 700;
            line-height: 1;
        }

        /* Animated error icon */
        .error-icon {
            animation: shake 1.5s infinite;
        }

        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-5px); }
            75% { transform: translateX(5px); }
        }

        .btn-primary {
            background: linear-gradient(135deg, var(--dmu-blue), #002244);
            border: none;
            font-weight: 600;
        }

        .btn-primary:hover {
            background: linear-gradient(135deg, #002244, #001122);
        }

        .btn-outline-primary {
            border-color: var(--dmu-blue);
            color: var(--dmu-blue);
        }

        .btn-outline-primary:hover {
            background: var(--dmu-blue);
            color: #fff;
        }

        /* Dark mode */
        [data-bs-theme="dark"] body {
            background: linear-gradient(
                            rgba(0,0,0,0.8),
                            rgba(0,0,0,0.9)
                        ),
                        url('${ctx}/images/dmu-campus-dark.webp') center / cover no-repeat scroll;
        }

        [data-bs-theme="dark"] .auth-card {
            background: rgba(30, 30, 30, 0.85);
            color: #ddd;
            border-color: rgba(255,255,255,0.1);
        }

        [data-bs-theme="dark"] .text-muted { color: #bbb !important; }

        [data-bs-theme="dark"] .btn-outline-primary {
            border-color: var(--dmu-gold);
            color: var(--dmu-gold);
        }

        [data-bs-theme="dark"] .btn-outline-primary:hover {
            background: var(--dmu-gold);
            color: #000;
        }

        .portal-footer {
            text-align: center;
            color: rgba(255,255,255,0.8);
            font-size: 0.8rem;
            margin-top: 1.5rem;
        }

        [data-bs-theme="dark"] .portal-footer {
            color: rgba(255,255,255,0.5);
        }

        @media(max-width:576px) {
            .auth-card {
                margin: 10px;
                border-radius: 1rem;
            }
        }
    </style>
</head>
<body data-context-path="${ctx}" data-authenticated="${not empty sessionScope.user ? 'true' : 'false'}">

<div class="container" role="main" aria-labelledby="errorHeading">
    <div class="row justify-content-center">
        <div class="col-12 col-md-8 col-lg-7">
            <div class="auth-card card" role="alert" aria-live="polite">
                <div class="card-header">
                    <div class="university-logo">
                        <c:choose>
                            <c:when test="${logoExists}">
                                <img src="${ctx}/images/dmu-logo.svg" alt="DMU Logo">
                            </c:when>
                            <c:otherwise>
                                <i class="fas fa-university"></i>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <h4 class="mb-1">Debre Markos University</h4>
                    <p class="mb-0 small">Student Management Portal</p>
                </div>

                <div class="card-body text-center p-4">
                    <!-- Dynamic status code -->
                    <div id="errorHeading" class="error-code text-danger mb-2">
                        <c:out value="${statusCode != 0 ? statusCode : 403}"/>
                    </div>

                    <!-- Dynamic icon & message -->
                    <c:choose>
                        <c:when test="${statusCode == 404}">
                            <i class="fas fa-map-signs fa-3x text-warning mb-3 error-icon"></i>
                            <h5 class="fw-bold mb-2">Page Not Found</h5>
                            <p class="text-muted mb-4">
                                The page you requested does not exist or has been moved.
                            </p>
                        </c:when>
                        <c:when test="${statusCode == 500}">
                            <i class="fas fa-server fa-3x text-danger mb-3 error-icon"></i>
                            <h5 class="fw-bold mb-2">Internal Server Error</h5>
                            <p class="text-muted mb-4">
                                Something went wrong on our end. Please try again later.
                            </p>
                        </c:when>
                        <c:when test="${sessionExpired}">
                            <i class="fas fa-clock fa-3x text-warning mb-3 error-icon"></i>
                            <h5 class="fw-bold mb-2">Session Expired</h5>
                            <p class="text-muted mb-4">
                                Your session has expired. Please log in again.
                            </p>
                        </c:when>
                        <c:otherwise>
                            <i class="fas fa-lock fa-3x text-danger mb-3 error-icon"></i>
                            <h5 class="fw-bold mb-2">Access Denied</h5>
                            <p class="text-muted mb-4">
                                You do not have permission to access this resource.
                            </p>
                        </c:otherwise>
                    </c:choose>

                    <!-- Error Reference ID for support -->
                    <div class="mb-3">
                        <small class="text-muted">
                            <strong>Reference ID:</strong> <code>ERR-<c:out value="${errorId}"/></code>
                        </small>
                    </div>

                    <!-- Navigation buttons -->
                    <div class="d-flex justify-content-center flex-wrap gap-2">
                        <button onclick="history.back()" class="btn btn-outline-secondary" aria-label="Go back">
                            <i class="fas fa-arrow-left me-1"></i> Go Back
                        </button>

                        <c:choose>
                            <c:when test="${not empty sessionScope.user}">
                                <a href="${ctx}/dashboard" class="btn btn-primary" aria-label="Go to Dashboard">
                                    <i class="fas fa-home me-1"></i> Go to Dashboard
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${ctx}/login" class="btn btn-outline-primary" aria-label="Login">
                                    <i class="fas fa-sign-in-alt me-1"></i> Login
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Support section -->
                    <hr>
                    <div class="text-muted small">
                        <i class="fas fa-headset me-1"></i> <strong>Need Help?</strong><br>
                        ICT Help Desk<br>
                        <a href="mailto:support@dmu.edu.et">support@dmu.edu.et</a><br>
                        <i class="fas fa-phone-alt"></i> +251-123-456789<br>
                        <a href="${ctx}/support/ticket" class="btn btn-sm btn-outline-primary mt-2">
                            <i class="fas fa-ticket-alt me-1"></i> Create Support Ticket
                        </a>
                    </div>
                </div>

                <!-- Dark mode toggle (ux.js will bind automatically) -->
                <div class="text-center pb-3">
                    <button id="darkModeToggle" class="btn btn-sm btn-link text-decoration-none" aria-label="Toggle dark mode">
                        <i class="fas fa-moon"></i>
                    </button>
                </div>
            </div>

            <div class="portal-footer">
                &copy; <c:out value="${currentYear}" default="2026"/> Debre Markos University ICT Directorate
            </div>
        </div>
    </div>
</div>

<script src="${ctx}/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/js/ux.js"></script>
</body>
</html>