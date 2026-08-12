<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Two‑Factor Authentication Setup - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .container-narrow { max-width: 550px; margin: 30px auto; }
        .qr-code { max-width: 220px; margin: 20px auto; }
        .two-factor-success-icon { font-size: 3rem; color: #198754; }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill" aria-hidden="true"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/profile/myprofile">
                            <i class="bi bi-person-circle" aria-hidden="true"></i> My Profile
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/profile/change-password">
                            <i class="bi bi-key" aria-hidden="true"></i> Change Password
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="${pageContext.request.contextPath}/profile/setup-2fa">
                            <i class="bi bi-shield-lock" aria-hidden="true"></i> Two‑Factor Auth
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right" aria-hidden="true"></i> Logout
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container container-narrow">
        <div class="card shadow">
            <div class="card-header bg-info text-white">
                <h4 class="mb-0"><i class="bi bi-shield-lock" aria-hidden="true"></i> Two‑Factor Authentication</h4>
            </div>
            <div class="card-body">
                <!-- Flash Messages -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert" aria-live="polite">
                        <i class="bi bi-check-circle" aria-hidden="true"></i> <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="assertive">
                        <i class="bi bi-exclamation-triangle" aria-hidden="true"></i> <c:out value="${errorMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- ---------------------------------------------------------------------- -->
                <!--  STATE: 2FA Disabled – No pending setup                              -->
                <!-- ---------------------------------------------------------------------- -->
                <c:if test="${twoFactorState eq 'DISABLED'}">
                    <p class="text-muted">Two‑factor authentication adds an extra layer of security to your account. After enabling it, you will need to enter a code from your authenticator app each time you log in.</p>
                    <div class="text-center mt-4">
                        <form action="${pageContext.request.contextPath}/profile/setup-2fa" method="post">
                            <input type="hidden" name="action" value="start">
                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                            <button type="submit" class="btn btn-success">
                                <i class="bi bi-plus-circle" aria-hidden="true"></i> Enable Two‑Factor Authentication
                            </button>
                        </form>
                    </div>
                </c:if>

                <!-- ---------------------------------------------------------------------- -->
                <!--  STATE: Setup in progress (secret generated but not confirmed)        -->
                <!-- ---------------------------------------------------------------------- -->
                <c:if test="${twoFactorState eq 'SETUP_PENDING'}">
                    <h5 class="mb-3">Scan QR Code</h5>
                    <p>Open your authenticator app (e.g., Google Authenticator, Authy) and scan the QR code below, or enter the key manually.</p>
                    <div class="text-center">
                        <!-- Secret NO LONGER passed as query parameter – servlet retrieves it from pending state -->
                        <img src="${pageContext.request.contextPath}/profile/2fa-qr"
                             alt="QR code for two‑factor authentication"
                             class="qr-code"
                             width="220"
                             height="220"
                             loading="lazy">
                    </div>
                    <div class="mb-3">
                        <label for="secretKey" class="form-label">Manual Entry Key</label>
                        <div class="input-group">
                            <input type="text" class="form-control" id="secretKey" value="${fn:escapeXml(secretKey)}"
                                   readonly autocomplete="off"
                                   aria-label="Two-factor authentication secret key">
                            <button type="button" class="btn btn-outline-secondary" id="copySecretBtn">Copy</button>
                        </div>
                    </div>

                    <h5 class="mb-3 mt-4">Verify Setup</h5>
                    <p>Enter the 6‑digit code from your authenticator app to confirm.</p>
                    <form action="${pageContext.request.contextPath}/profile/setup-2fa" method="post" id="verifyForm">
                        <input type="hidden" name="action" value="verify">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <div class="mb-3">
                            <label for="totpCode" class="form-label">Authentication Code</label>
                            <input type="text" class="form-control form-control-lg text-center"
                                   id="totpCode" name="totpCode"
                                   maxlength="6" minlength="6"
                                   pattern="[0-9]{6}"
                                   inputmode="numeric"
                                   autocomplete="one-time-code"
                                   placeholder="123456"
                                   required
                                   aria-describedby="totpHelp">
                            <div id="totpHelp" class="form-text">Enter the 6‑digit code from your authenticator app.</div>
                        </div>
                        <div class="d-flex gap-2 justify-content-end">
                            <button type="submit" class="btn btn-primary" id="verifyBtn">
                                <i class="bi bi-check-lg" aria-hidden="true"></i> Verify & Enable
                            </button>
                        </div>
                    </form>
                </c:if>

                <!-- ---------------------------------------------------------------------- -->
                <!--  STATE: 2FA Enabled                                                  -->
                <!-- ---------------------------------------------------------------------- -->
                <c:if test="${twoFactorState eq 'ENABLED'}">
                    <div class="text-center">
                        <i class="bi bi-shield-check two-factor-success-icon" aria-hidden="true"></i>
                        <h5 class="mt-3">Two‑Factor Authentication is Active</h5>
                        <p class="text-muted">Your account is protected with an additional layer of security.</p>
                    </div>

                    <!-- Recovery codes section (if generated) -->
                    <c:if test="${not empty recoveryCodes}">
                        <div class="alert alert-warning mt-4">
                            <h6><i class="bi bi-exclamation-triangle-fill me-2" aria-hidden="true"></i>Recovery Codes</h6>
                            <p class="small mb-2">Store these codes safely. Each code can only be used once.</p>
                            <ul class="list-unstyled small">
                                <c:forEach var="code" items="${recoveryCodes}">
                                    <li><code><c:out value="${code}"/></code></li>
                                </c:forEach>
                            </ul>
                            <button type="button" class="btn btn-sm btn-outline-secondary" id="downloadRecoveryBtn">
                                <i class="bi bi-download" aria-hidden="true"></i> Download
                            </button>
                        </div>
                    </c:if>

                    <!-- Disable form requires current password -->
                    <div class="mt-4">
                        <h5>Disable Two‑Factor Authentication</h5>
                        <form action="${pageContext.request.contextPath}/profile/setup-2fa" method="post">
                            <input type="hidden" name="action" value="disable">
                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                            <div class="mb-3">
                                <label for="currentPassword" class="form-label">Current Password</label>
                                <input type="password" class="form-control" id="currentPassword" name="currentPassword"
                                       autocomplete="current-password" required>
                            </div>
                            <div class="mb-3">
                                <label for="disableTotp" class="form-label">Authenticator Code (Optional)</label>
                                <input type="text" class="form-control form-control-lg text-center"
                                       id="disableTotp" name="totpCode"
                                       maxlength="6" minlength="6"
                                       pattern="[0-9]{6}"
                                       inputmode="numeric"
                                       autocomplete="one-time-code"
                                       placeholder="123456">
                                <div class="form-text">If you cannot access your authenticator, leave blank and only use password.</div>
                            </div>
                            <button type="submit" class="btn btn-outline-danger" id="disableBtn">
                                <i class="bi bi-x-circle" aria-hidden="true"></i> Disable Two‑Factor Authentication
                            </button>
                        </form>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (should be moved to shared layout) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Page-specific JavaScript (move to /js/profile/setup-2fa.js later) -->
    <script>
        // Copy secret key to clipboard – no inline onclick
        document.getElementById('copySecretBtn')?.addEventListener('click', async () => {
            const secretInput = document.getElementById('secretKey');
            if (!secretInput) return;
            try {
                await navigator.clipboard.writeText(secretInput.value);
            } catch (err) {
                alert('Unable to copy secret. Please copy it manually.');
            }
        });

        // Double-submit prevention for verify form
        const verifyForm = document.getElementById('verifyForm');
        const verifyBtn = document.getElementById('verifyBtn');
        verifyForm?.addEventListener('submit', function() {
            if (verifyBtn) {
                verifyBtn.disabled = true;
                verifyBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Verifying...';
            }
        });

        // Download recovery codes as text file (if present)
        document.getElementById('downloadRecoveryBtn')?.addEventListener('click', function() {
            const codes = Array.from(document.querySelectorAll('.alert ul code')).map(el => el.textContent).join('\n');
            const blob = new Blob([codes], { type: 'text/plain' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'recovery-codes.txt';
            a.click();
            URL.revokeObjectURL(url);
        });
    </script>
</body>
</html>