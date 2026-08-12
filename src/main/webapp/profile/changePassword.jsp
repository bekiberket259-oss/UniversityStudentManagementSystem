<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Change Password - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 500px; margin: 30px auto; }
        .password-toggle { cursor: pointer; }
        .strength-meter { height: 5px; width: 100%; background: #eee; margin-top: 5px; border-radius: 5px; }
        .strength-meter-bar { height: 100%; border-radius: 5px; transition: width 0.3s; }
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/dashboard">
                            <i class="bi bi-speedometer2" aria-hidden="true"></i> Dashboard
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

    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-warning text-dark">
                <h4 class="mb-0"><i class="bi bi-key" aria-hidden="true"></i> Change Password</h4>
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

                <form action="${pageContext.request.contextPath}/account/change-password" method="post"
                      id="changePasswordForm" novalidate>
                    <!-- CSRF Token -->
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                    <!-- Current Password -->
                    <div class="mb-3">
                        <label for="currentPassword" class="form-label">Current Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control ${not empty errors.currentPassword ? 'is-invalid' : ''}"
                                   id="currentPassword" name="currentPassword"
                                   autocomplete="current-password" required
                                   placeholder="Enter current password"
                                   aria-describedby="currentPasswordFeedback">
                            <button type="button" class="btn btn-outline-secondary password-toggle"
                                    data-target="currentPassword" aria-label="Show current password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div class="invalid-feedback" id="currentPasswordFeedback">
                            <c:out value="${errors.currentPassword}" default="Current password is required."/>
                        </div>
                    </div>

                    <!-- New Password -->
                    <div class="mb-3">
                        <label for="newPassword" class="form-label">New Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control ${not empty errors.newPassword ? 'is-invalid' : ''}"
                                   id="newPassword" name="newPassword"
                                   autocomplete="new-password"
                                   minlength="12" maxlength="128"
                                   placeholder="Enter new password (min 12 characters)"
                                   aria-describedby="newPasswordFeedback passwordRules"
                                   pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{12,128}$"
                                   required>
                            <button type="button" class="btn btn-outline-secondary password-toggle"
                                    data-target="newPassword" aria-label="Show new password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div class="invalid-feedback" id="newPasswordFeedback">
                            <c:out value="${errors.newPassword}" default="Must be 12-128 characters, include uppercase, lowercase, number, and special character."/>
                        </div>
                        <small id="passwordRules" class="form-text text-muted">
                            12+ characters, uppercase, lowercase, number, special character.
                        </small>
                        <div class="strength-meter mt-1">
                            <div id="strengthBar" class="strength-meter-bar" style="width:0%;"></div>
                        </div>
                        <small id="strengthText" class="form-text"></small>
                    </div>

                    <!-- Confirm New Password -->
                    <div class="mb-3">
                        <label for="confirmPassword" class="form-label">Confirm New Password</label>
                        <div class="input-group">
                            <input type="password" class="form-control ${not empty errors.confirmPassword ? 'is-invalid' : ''}"
                                   id="confirmPassword" name="confirmPassword"
                                   autocomplete="new-password" required
                                   placeholder="Re‑enter new password"
                                   aria-describedby="confirmPasswordFeedback">
                            <button type="button" class="btn btn-outline-secondary password-toggle"
                                    data-target="confirmPassword" aria-label="Show confirm password">
                                <i class="bi bi-eye"></i>
                            </button>
                        </div>
                        <div class="invalid-feedback" id="confirmPasswordFeedback">
                            <c:out value="${errors.confirmPassword}" default="Passwords do not match."/>
                        </div>
                    </div>

                    <!-- Buttons -->
                    <div class="d-flex justify-content-end gap-2 mt-4">
                        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary">
                            Cancel
                        </a>
                        <button type="submit" class="btn btn-warning" id="submitBtn">
                            <i class="bi bi-save" aria-hidden="true"></i> Change Password
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (should be moved to shared layout eventually) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Password validation and UX (move to /js/account/change-password.js later) -->
    <script>
        (function() {
            'use strict';
            const form = document.getElementById('changePasswordForm');
            const submitBtn = document.getElementById('submitBtn');
            const newPassword = document.getElementById('newPassword');
            const confirmPassword = document.getElementById('confirmPassword');
            const strengthBar = document.getElementById('strengthBar');
            const strengthText = document.getElementById('strengthText');

            // Toggle password visibility with accessible label
            document.querySelectorAll('.password-toggle').forEach(function(btn) {
                btn.addEventListener('click', function() {
                    const targetId = this.getAttribute('data-target');
                    const input = document.getElementById(targetId);
                    if (!input) return;
                    const isPassword = input.type === 'password';
                    input.type = isPassword ? 'text' : 'password';
                    const icon = this.querySelector('i');
                    if (icon) {
                        icon.classList.toggle('bi-eye');
                        icon.classList.toggle('bi-eye-slash');
                    }
                    this.setAttribute('aria-label',
                        isPassword ? 'Hide ' + targetId : 'Show ' + targetId);
                });
            });

            // Real-time confirm password matching
            confirmPassword.addEventListener('input', function() {
                if (this.value !== newPassword.value) {
                    this.setCustomValidity('Passwords do not match.');
                    this.classList.add('is-invalid');
                } else {
                    this.setCustomValidity('');
                    this.classList.remove('is-invalid');
                }
            });

            // Password strength indicator (client-side, for UX only)
            newPassword.addEventListener('input', function() {
                const val = this.value;
                let strength = 0;
                if (val.length >= 12) strength++;
                if (/[a-z]/.test(val)) strength++;
                if (/[A-Z]/.test(val)) strength++;
                if (/\d/.test(val)) strength++;
                if (/[^A-Za-z0-9]/.test(val)) strength++;

                let width = 0;
                let color = '#dc3545';
                let text = '';
                if (strength <= 2) { width = 25; color = '#dc3545'; text = 'Weak'; }
                else if (strength === 3) { width = 50; color = '#ffc107'; text = 'Fair'; }
                else if (strength === 4) { width = 75; color = '#0d6efd'; text = 'Good'; }
                else { width = 100; color = '#198754'; text = 'Strong'; }

                strengthBar.style.width = width + '%';
                strengthBar.style.backgroundColor = color;
                strengthText.textContent = text;
                strengthText.style.color = color;
            });

            // Form submission
            form.addEventListener('submit', function(event) {
                // Remove old validation
                form.querySelectorAll('.is-invalid').forEach(el => el.classList.remove('is-invalid'));
                form.classList.remove('was-validated');

                let valid = true;

                // Validate new password pattern
                const passwordPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{12,128}$/;
                if (!passwordPattern.test(newPassword.value)) {
                    newPassword.classList.add('is-invalid');
                    valid = false;
                }

                // Validate confirmation match
                if (newPassword.value !== confirmPassword.value) {
                    confirmPassword.classList.add('is-invalid');
                    valid = false;
                }

                if (!valid) {
                    event.preventDefault();
                    event.stopPropagation();
                    form.classList.add('was-validated');
                    return;
                }

                // Prevent double submission
                if (submitBtn.dataset.submitting === 'true') {
                    event.preventDefault();
                    return;
                }
                submitBtn.dataset.submitting = 'true';
                submitBtn.disabled = true;
                submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Changing...';
            });
        })();
    </script>
</body>
</html>