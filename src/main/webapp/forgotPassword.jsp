<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%
    // Never cache this page
    response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setDateHeader("Expires", 0);
%>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<%-- CSRF token must exist – otherwise redirect to error page (safe now because servlet sets it) --%>
<c:if test="${empty sessionScope.csrfToken}">
    <c:redirect url="${ctx}/error?code=403"/>
</c:if>

<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, viewport-fit=cover">
    <title>Forgot Password – DMU Student Portal</title>
    <link href="${ctx}/css/bootstrap.min.css" rel="stylesheet">
    <link href="${ctx}/css/all.min.css" rel="stylesheet">
    <link href="${ctx}/themes/university/theme.css" rel="stylesheet">
    <!-- Uncomment if you have these CSS files; otherwise remove the line -->
    <!-- <link href="${ctx}/css/auth.css" rel="stylesheet"> -->
</head>
<body data-context-path="${ctx}" data-authenticated="false">
    <div class="container">
        <div class="row justify-content-center">
            <div class="col-12 col-md-8 col-lg-6">
                <div class="auth-card card">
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
                    </div>

                    <div class="card-body p-4">
                        <div class="text-center mb-3">
                            <h5 class="fw-bold">Forgot Your Password?</h5>
                            <p class="text-muted small">
                                Enter your registered email address.<br>
                                The reset link will expire after <strong>15 minutes</strong>.
                            </p>
                        </div>

                        <%-- Server‑side messages --%>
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

                        <form id="forgotPasswordForm" action="${ctx}/forgotPassword" method="post" novalidate>
                            <!-- CSRF token – now properly set by the servlet -->
                            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

                            <div class="form-floating mb-3">
                                <input type="email" name="email" id="email"
                                       class="form-control" placeholder="Email address"
                                       autocomplete="email"
                                       maxlength="100"
                                       value="<c:out value='${param.email}'/>"
                                       required
                                       aria-describedby="emailHelp">
                                <label for="email"><i class="fas fa-envelope me-1"></i> Email Address</label>
                                <div id="emailHelp" class="form-text">
                                    Use your university registered email address.<br>
                                    <small>(e.g., <em>firstname.lastname@dmu.edu.et</em>)</small>
                                </div>
                            </div>

                            <button type="submit" id="resetButton" class="btn btn-primary w-100 py-2">
                                <i class="fas fa-paper-plane me-1"></i>
                                <span id="buttonText">Send Reset Link</span>
                            </button>
                        </form>

                        <div class="text-center mt-3">
                            <a href="${ctx}/login" class="text-decoration-none small">
                                <i class="fas fa-arrow-left me-1"></i> Back to Login
                            </a>
                        </div>
                    </div>
                </div>
                <div class="portal-footer">
                    &copy; <c:out value="${currentYear}" default="2026"/> Debre Markos University ICT Directorate
                </div>
            </div>
        </div>
    </div>

    <script src="${ctx}/js/bootstrap.bundle.min.js"></script>
    <!-- Uncomment if you have auth.js; otherwise it's harmless -->
    <!-- <script src="${ctx}/js/auth.js"></script> -->
</body>
</html>