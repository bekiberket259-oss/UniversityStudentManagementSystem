<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error – DMU Student Portal</title>
    <!-- Local Bootstrap 5 CSS -->
    <link href="css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome (local) -->
    <link href="css/all.min.css" rel="stylesheet">

    <style>
        :root {
            --dmu-blue: #003366;
            --dmu-gold: #C8963E;
            --dmu-blue-rgb: 0, 51, 102;
            --dmu-gold-rgb: 200, 150, 62;
        }
        body {
            background: linear-gradient(135deg, rgba(var(--dmu-blue-rgb), 0.85) 0%, rgba(0,20,50,0.95) 100%);
            min-height: 100dvh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            color: #333;
            transition: background 0.3s, color 0.3s;
        }
        body.dark-mode {
            background: linear-gradient(135deg, rgba(0,0,0,0.9) 0%, rgba(20,20,20,0.95) 100%);
        }
        .error-card {
            max-width: 560px; width: 100%;
            background: rgba(255,255,255,0.9);
            backdrop-filter: blur(15px); -webkit-backdrop-filter: blur(15px);
            border: 1px solid rgba(255,255,255,0.4);
            border-radius: 1.5rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
            animation: fadeInUp 0.6s ease;
        }
        @keyframes fadeInUp {
            from { opacity: 0; transform: translateY(30px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .error-card .card-header {
            background: linear-gradient(135deg, var(--dmu-blue), #002244);
            color: #fff;
            border-radius: 1.5rem 1.5rem 0 0;
            padding: 1.5rem;
            text-align: center;
        }
        .university-logo {
            width: 70px; height: 70px;
            background: rgba(255,255,255,0.2);
            border-radius: 50%;
            display: flex; align-items: center; justify-content: center;
            margin: 0 auto 0.5rem auto;
            border: 2px solid var(--dmu-gold);
        }
        .university-logo img { width: 50px; height: 50px; object-fit: contain; }
        .university-logo i { font-size: 2rem; color: var(--dmu-gold); }
        .error-code { font-size: 3.5rem; font-weight: 700; line-height: 1; }
        .btn-primary {
            background: linear-gradient(135deg, var(--dmu-blue), #002244); border: none; font-weight: 600;
        }
        .btn-primary:hover { background: linear-gradient(135deg, #002244, #001122); }
        .btn-outline-primary { border-color: var(--dmu-blue); color: var(--dmu-blue); }
        .btn-outline-primary:hover { background: var(--dmu-blue); color: #fff; }
        .btn-danger { background: #dc3545; border: none; font-weight: 600; }
        .btn-danger:hover { background: #b52a37; }
        body.dark-mode .error-card { background: rgba(30,30,30,0.85); color: #ddd; border-color: rgba(255,255,255,0.1); }
        body.dark-mode .text-muted { color: #bbb !important; }
        body.dark-mode .btn-outline-primary { border-color: var(--dmu-gold); color: var(--dmu-gold); }
        body.dark-mode .btn-outline-primary:hover { background: var(--dmu-gold); color: #000; }
        .portal-footer { color: rgba(255,255,255,0.8); font-size: 0.8rem; }
        body.dark-mode .portal-footer { color: rgba(255,255,255,0.5); }
        .countdown { font-weight: bold; }
        @media(max-width:576px) {
            .error-card { margin: 10px; border-radius: 1rem; }
        }
    </style>
</head>
<body>
<div class="container" role="main" aria-labelledby="errorHeading">
    <div class="row justify-content-center">
        <div class="col-12 col-md-8 col-lg-7">
            <div class="error-card card" role="alert" aria-live="polite">
                <div class="card-header">
                    <div class="university-logo">
                        <c:choose>
                            <c:when test="${logoExists}"><img src="images/dmu-logo.svg" alt="DMU Logo"></c:when>
                            <c:otherwise><i class="fas fa-university"></i></c:otherwise>
                        </c:choose>
                    </div>
                    <h4 class="mb-1">Debre Markos University</h4>
                    <p class="mb-0 small">Student Management Portal</p>
                </div>

                <div class="card-body text-center p-4">
                    <!-- Status code -->
                    <c:if test="${not empty statusCode}">
                        <div id="errorHeading" class="error-code text-danger mb-2"><c:out value="${statusCode}"/></div>
                    </c:if>

                    <!-- Error icon -->
                    <c:choose>
                        <c:when test="${statusCode == 404}">
                            <i class="fas fa-map-marked-alt fa-3x text-warning mb-3"></i>
                        </c:when>
                        <c:when test="${statusCode == 403}">
                            <i class="fas fa-lock fa-3x text-danger mb-3"></i>
                        </c:when>
                        <c:when test="${statusCode == 401}">
                            <i class="fas fa-user-lock fa-3x text-danger mb-3"></i>
                        </c:when>
                        <c:when test="${statusCode == 500}">
                            <i class="fas fa-server fa-3x text-danger mb-3"></i>
                        </c:when>
                        <c:when test="${statusCode == 503}">
                            <i class="fas fa-tools fa-3x text-danger mb-3"></i>
                        </c:when>
                        <c:when test="${statusCode == 429}">
                            <i class="fas fa-hourglass-half fa-3x text-warning mb-3"></i>
                        </c:when>
                        <c:otherwise>
                            <i class="fas fa-exclamation-triangle fa-3x text-warning mb-3"></i>
                        </c:otherwise>
                    </c:choose>

                    <h5 class="fw-bold mb-2">
                        <c:choose>
                            <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}"/></c:when>
                            <c:when test="${statusCode == 404}">Page not found</c:when>
                            <c:when test="${statusCode == 403}">Access denied</c:when>
                            <c:when test="${statusCode == 401}">Authentication required</c:when>
                            <c:when test="${statusCode == 500}">Internal server error</c:when>
                            <c:when test="${statusCode == 503}">Service temporarily unavailable</c:when>
                            <c:when test="${statusCode == 429}">Too many requests</c:when>
                            <c:otherwise>An unexpected error occurred</c:otherwise>
                        </c:choose>
                    </h5>

                    <p class="text-muted mb-2">
                        <c:choose>
                            <c:when test="${statusCode == 404}">The page you requested does not exist or has been moved.</c:when>
                            <c:when test="${statusCode == 403}">You do not have permission to access this resource.</c:when>
                            <c:when test="${statusCode == 401}">Please log in to access this page.</c:when>
                            <c:when test="${statusCode == 500}">Something went wrong on our end. Please try again later.</c:when>
                            <c:when test="${statusCode == 503}">The server is currently undergoing maintenance. Please check back soon.</c:when>
                            <c:when test="${statusCode == 429}">
                                <c:choose>
                                    <c:when test="${not empty retryAfterSeconds}">
                                        Please wait <strong><c:out value="${retryAfterSeconds}"/></strong> seconds before trying again.
                                    </c:when>
                                    <c:otherwise>
                                        You have sent too many requests. Please wait a moment before trying again.
                                    </c:otherwise>
                                </c:choose>
                            </c:when>
                            <c:otherwise>Please try refreshing the page or contact the ICT helpdesk.</c:otherwise>
                        </c:choose>
                    </p>

                    <!-- Reference ID & Timestamp (set by ErrorServlet/Filter) -->
                    <div class="mb-3">
                        <small class="text-muted">
                            <strong>Reference ID:</strong> <code><c:out value="${referenceId}"/></code><br>
                            <strong>Time:</strong> <c:out value="${timestamp}"/>
                        </small>
                    </div>

                    <!-- Action buttons -->
                    <div class="d-flex justify-content-center flex-wrap gap-2">
                        <%-- Conditional navigation: dashboard only if authenticated, else login --%>
                        <c:choose>
                            <c:when test="${authenticated}">
                                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary" aria-label="Go to Dashboard">
                                    <i class="fas fa-home me-1"></i> Go to Dashboard
                                </a>
                            </c:when>
                            <c:otherwise>
                                <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-primary" aria-label="Login">
                                    <i class="fas fa-sign-in-alt me-1"></i> Login
                                </a>
                            </c:otherwise>
                        </c:choose>

                        <%-- Retry button for 500/503 (GET only, no form resubmission) --%>
                        <c:if test="${statusCode == 500 or statusCode == 503}">
                            <button class="btn btn-danger" onclick="location.reload()" aria-label="Retry">
                                <i class="fas fa-redo-alt me-1"></i> Retry
                            </button>
                        </c:if>
                    </div>

                    <!-- Auto-redirect countdown for 401/403 (to the appropriate page) -->
                    <c:if test="${statusCode == 401 or statusCode == 403}">
                        <p class="mt-3 small text-muted">
                            Redirecting in <span id="countdown" class="countdown">10</span> seconds…
                        </p>
                    </c:if>

                    <!-- Support section (contact info from configuration) -->
                    <hr>
                    <div class="text-muted small">
                        <i class="fas fa-headset me-1"></i> <strong>Need Help?</strong><br>
                        ICT Help Desk<br>
                        <a href="mailto:${supportEmail}"><c:out value="${supportEmail}"/></a><br>
                        <i class="fas fa-phone-alt"></i> <c:out value="${supportPhone}"/>
                    </div>
                </div>

                <!-- Dark mode toggle -->
                <div class="text-center pb-3">
                    <button id="darkModeToggle" class="btn btn-sm btn-link text-decoration-none" aria-label="Toggle dark mode">
                        <i class="fas fa-moon"></i>
                    </button>
                </div>
            </div>
            <div class="portal-footer text-center mt-3">
                © ${currentYear} Debre Markos University ICT Directorate
            </div>
        </div>
    </div>
</div>

<script src="js/bootstrap.bundle.min.js"></script>
<script>
    // Dark mode persistence (matches login page)
    (function() {
        var darkToggle = document.getElementById('darkModeToggle');
        var body = document.body;
        if (window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches) {
            if (!localStorage.getItem('dmuTheme')) {
                body.classList.add('dark-mode');
                darkToggle.querySelector('i').classList.replace('fa-moon', 'fa-sun');
            }
        }
        if (localStorage.getItem('dmuTheme') === 'dark') {
            body.classList.add('dark-mode');
            darkToggle.querySelector('i').classList.replace('fa-moon', 'fa-sun');
        }
        darkToggle.addEventListener('click', function () {
            body.classList.toggle('dark-mode');
            var isDark = body.classList.contains('dark-mode');
            var icon = this.querySelector('i');
            if (isDark) {
                icon.classList.replace('fa-moon', 'fa-sun');
                localStorage.setItem('dmuTheme', 'dark');
            } else {
                icon.classList.replace('fa-sun', 'fa-moon');
                localStorage.setItem('dmuTheme', 'light');
            }
        });
    })();

    // Auto-redirect countdown for 401/403
    var countdownEl = document.getElementById('countdown');
    if (countdownEl) {
        var seconds = parseInt(countdownEl.textContent, 10);
        var authenticated = <c:out value="${authenticated}" default="false"/>;
        var targetUrl = authenticated ? '${pageContext.request.contextPath}/dashboard' : '${pageContext.request.contextPath}/login';
        var interval = setInterval(function() {
            seconds--;
            countdownEl.textContent = seconds;
            if (seconds <= 0) {
                clearInterval(interval);
                window.location.href = targetUrl;
            }
        }, 1000);
    }

    // Keyboard shortcut: Escape goes to dashboard or login
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            e.preventDefault();
            <c:choose>
                <c:when test="${authenticated}">window.location.href = '${pageContext.request.contextPath}/dashboard';</c:when>
                <c:otherwise>window.location.href = '${pageContext.request.contextPath}/login';</c:otherwise>
            </c:choose>
        }
    });
</script>
</body>
</html>