<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>
<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <meta http-equiv="Content-Security-Policy"
          content="default-src 'self'; style-src 'self'; script-src 'self'; img-src 'self' data:; font-src 'self';">
    <title>DMU Student Portal – Login</title>

    <!-- Local assets (use context path) -->
    <link href="${ctx}/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/all.min.css" rel="stylesheet">
    <link href="${ctx}/themes/university/theme.css" rel="stylesheet">

    <style>
        :root {
            --dmu-blue: #003366;
            --dmu-gold: #C8963E;
            --dmu-blue-rgb: 0, 51, 102;
            --dmu-gold-rgb: 200, 150, 62;
        }
        body {
            background: linear-gradient(rgba(var(--dmu-blue-rgb), 0.75), rgba(var(--dmu-blue-rgb), 0.85)),
                        url('${ctx}/images/dmu-campus.webp') center / cover no-repeat fixed;
            min-height: 100dvh;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            transition: background 0.3s, color 0.3s;
        }
        .login-card {
            max-width: 440px; width: 100%;
            background: rgba(255, 255, 255, 0.85);
            backdrop-filter: blur(15px); -webkit-backdrop-filter: blur(15px);
            border: 1px solid rgba(255,255,255,0.3);
            border-radius: 1.5rem;
            box-shadow: 0 20px 40px rgba(0,0,0,0.2);
            animation: slideUp 0.8s ease;
        }
        @keyframes slideUp {
            from { opacity: 0; transform: translateY(50px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .login-card .card-header {
            background: linear-gradient(135deg, var(--dmu-blue), #002244);
            color: #fff; text-align: center;
            border-radius: 1.5rem 1.5rem 0 0;
            padding: 1.5rem;
        }
        .university-logo {
            width: 80px; height: 80px;
            background: rgba(255,255,255,0.2);
            border-radius: 50%;
            display: flex; align-items: center; justify-content: center;
            margin: 0 auto 0.5rem auto;
            border: 2px solid var(--dmu-gold);
        }
        .university-logo img { width: 60px; height: 60px; object-fit: contain; }
        .btn-primary {
            background: linear-gradient(135deg, var(--dmu-blue), #002244);
            border: none; font-weight: 600; transition: all 0.3s;
        }
        .btn-primary:hover {
            background: linear-gradient(135deg, #002244, #001122);
            transform: translateY(-1px); box-shadow: 0 4px 12px rgba(0,0,0,0.2);
        }
        .btn-primary:disabled { opacity: 0.7; cursor: not-allowed; }
        .form-floating > .form-control:focus {
            border-color: var(--dmu-gold);
            box-shadow: 0 0 0 0.2rem rgba(var(--dmu-gold-rgb), 0.25);
        }
        .password-toggle-btn {
            background: none; border: none; color: #6c757d;
            cursor: pointer; position: absolute; top: 50%; right: 1rem;
            transform: translateY(-50%);
        }
        .alert { font-size: 0.85rem; }

        /* Dark mode handled via data-bs-theme */
        [data-bs-theme="dark"] body {
            background: linear-gradient(rgba(0,0,0,0.8), rgba(0,0,0,0.9)),
                        url('${ctx}/images/dmu-campus-dark.webp') center / cover no-repeat fixed;
        }
        [data-bs-theme="dark"] .login-card {
            background: rgba(30,30,30,0.85); color: #ddd;
            border-color: rgba(255,255,255,0.1);
        }
        [data-bs-theme="dark"] .form-control { background-color: #2c2c2c; color: #fff; border-color: #444; }
        [data-bs-theme="dark"] .form-control:focus { background-color: #3a3a3a; }
        [data-bs-theme="dark"] .form-floating label { color: #aaa; }

        .system-status { font-size: 0.75rem; color: #6c757d; text-align: center; margin-top: 1rem; }
        .status-indicator {
            display: inline-block; width: 8px; height: 8px;
            border-radius: 50%; margin-right: 4px;
        }
        .status-up { background-color: #28a745; }
        .loading-overlay {
            display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%;
            background: rgba(0,0,0,0.6); z-index: 9999;
            justify-content: center; align-items: center; flex-direction: column; color: #fff;
        }
        .loading-overlay.show { display: flex; }
        @media(max-width:576px) {
            .login-card { margin: 10px; border-radius: 1rem; }
            .card-body { padding: 1.2rem !important; }
        }
        .portal-footer { text-align: center; color: rgba(255,255,255,0.7); font-size: 0.8rem; margin-top: 1.5rem; }
    </style>
</head>
<body data-context-path="${ctx}" data-authenticated="false">
    <!-- Loading overlay (used by ux.js) -->
    <div id="loadingOverlay" class="loading-overlay">
        <div class="spinner-border text-light mb-3" role="status"></div>
        <span>Authenticating with DMU Security Server…</span>
    </div>

    <noscript>
        <div class="alert alert-warning m-3 text-center">
            <i class="fas fa-exclamation-triangle"></i> JavaScript is required for full portal functionality.
        </div>
    </noscript>

    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-md-8 col-lg-6">
                <div class="login-card card">
                    <div class="card-header">
                        <div class="university-logo">
                            <c:choose>
                                <c:when test="${logoExists}">
                                    <img src="${ctx}/images/dmu-logo.svg" alt="DMU Logo">
                                </c:when>
                                <c:otherwise>
                                    <i class="fas fa-university fa-2x" style="color:var(--dmu-gold)"></i>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <h4 class="mb-1">Debre Markos University</h4>
                        <p class="mb-0 small">Student Management Portal</p>
                        <p class="mt-1 mb-0 fst-italic" style="font-size:0.8rem;">
                            <i class="fas fa-quote-left fa-xs"></i> Knowledge • Innovation • Excellence <i class="fas fa-quote-right fa-xs"></i>
                        </p>
                    </div>

                    <div class="card-body p-4">
                        <div class="text-center mb-3">
                            <h5 class="fw-bold">Welcome Back 👋</h5>
                            <p class="text-muted small">Access your academic information securely</p>
                        </div>

                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                <i class="fas fa-exclamation-circle"></i> <c:out value="${error}"/>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <c:if test="${not empty message}">
                            <div class="alert alert-success alert-dismissible fade show" role="alert">
                                <i class="fas fa-check-circle"></i> <c:out value="${message}"/>
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <c:if test="${not empty attemptsRemaining}">
                            <div class="alert alert-warning">
                                <i class="fas fa-exclamation-triangle"></i>
                                <strong><c:out value="${attemptsRemaining}"/></strong> attempt(s) remaining before account is temporarily locked.
                            </div>
                        </c:if>

                        <c:if test="${not empty rateLimitMessage}">
                            <div class="alert alert-info">
                                <i class="fas fa-clock"></i> <c:out value="${rateLimitMessage}"/>
                            </div>
                        </c:if>

                        <c:if test="${not empty csrfExpired}">
                            <div class="alert alert-warning">
                                <i class="fas fa-redo-alt"></i> Your session has expired. Please refresh the page.
                            </div>
                        </c:if>

                        <form id="loginForm" action="${ctx}/login" method="post" novalidate>
                            <!-- FIXED: use request attribute instead of session -->
                            <input type="hidden" name="_csrf" value="${csrfToken}">

                            <div class="form-floating mb-3">
                                <input type="text" name="username" id="username"
                                       class="form-control" placeholder="Username"
                                       autocomplete="username"
                                       maxlength="50"
                                       value="${param.username}"
                                       required autofocus
                                       aria-label="Username">
                                <label for="username"><i class="fas fa-user-graduate me-1"></i> Username</label>
                            </div>

                            <div class="form-floating mb-3 position-relative">
                                <input type="password" name="password" id="password"
                                       class="form-control" placeholder="Password" required
                                       autocomplete="current-password"
                                       maxlength="128"
                                       aria-label="Password">
                                <label for="password"><i class="fas fa-lock me-1"></i> Password</label>
                                <!-- Toggle button – ux.js will bind to this automatically -->
                                <button type="button" id="togglePassword"
                                        class="password-toggle-btn"
                                        data-password-toggle="password"
                                        aria-label="Toggle password visibility" aria-controls="password">
                                    <i class="fas fa-eye" id="toggleIcon"></i>
                                </button>
                            </div>

                            <div class="d-flex justify-content-between align-items-center mb-3">
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" id="rememberMe" name="rememberMe">
                                    <label class="form-check-label small" for="rememberMe">Remember me</label>
                                </div>
                                <a href="${ctx}/forgotPassword" class="text-decoration-none small">
                                    Forgot password?
                                </a>
                            </div>

                            <button type="submit" id="loginButton" class="btn btn-primary w-100 py-2">
                                <i class="fas fa-sign-in-alt me-1"></i>
                                <span id="buttonText">Sign In</span>
                            </button>
                        </form>

                        <!-- MFA placeholder (hidden by default) -->
                        <div id="mfaSection" class="mt-3 d-none">
                            <hr>
                            <p class="text-center small fw-bold">Two‑Factor Authentication</p>
                            <div class="form-floating mb-2">
                                <input type="text" id="mfaCode" class="form-control" placeholder="Verification Code"
                                       inputmode="numeric" pattern="[0-9]*" maxlength="6" autocomplete="one-time-code">
                                <label for="mfaCode">Enter 6‑digit code</label>
                            </div>
                            <button type="button" id="verifyMfaBtn" class="btn btn-outline-primary w-100">
                                <i class="fas fa-shield-alt me-1"></i> Verify
                            </button>
                        </div>

                        <div class="text-center mt-3">
                            <small class="text-muted">
                                <i class="fas fa-shield-alt"></i> <strong>🔒 Secure HTTPS Connection</strong>
                            </small>
                            <div class="d-flex justify-content-center gap-2 mt-1">
                                <span class="badge bg-light text-dark"><i class="fas fa-lock text-success"></i> Encrypted</span>
                                <span class="badge bg-light text-dark"><i class="fas fa-key text-warning"></i> 2FA</span>
                                <span class="badge bg-light text-dark"><i class="fas fa-user-shield text-info"></i> Session Protection</span>
                            </div>
                        </div>
                    </div>

                    <div class="card-footer bg-transparent border-top-0">
                        <div class="system-status">
                            <span><span class="status-indicator status-up"></span> System Operational</span>
                            <!-- Dark mode toggle (ux.js will handle clicks) -->
                            <button id="darkModeToggle" class="btn btn-sm btn-link text-decoration-none ms-2" title="Toggle dark mode">
                                <i class="fas fa-moon"></i>
                            </button>
                        </div>
                        <div class="text-center mt-1">
                            <small class="text-muted">
                                <i class="fa fa-history"></i> All login activities are monitored and recorded.
                            </small>
                        </div>
                    </div>
                </div>
                <div class="portal-footer">
                    &copy; <c:out value="${currentYear}" default="2026"/> Debre Markos University ICT Directorate
                </div>
            </div>
        </div>
    </div>

    <!-- External JavaScript (no inline scripts) -->
    <script src="${ctx}/js/bootstrap.bundle.min.js"></script>
    <script src="${ctx}/js/ux.js"></script>
</body>
</html>