<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="adminSettings" scope="request"/>
<c:set var="pageTitle" value="System Settings" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-cogs me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <div>
            <button type="button" class="btn btn-outline-primary me-2" id="restoreDefaultsBtn">
                <i class="fas fa-undo-alt me-1"></i> Restore Defaults
            </button>
            <button type="button" class="btn btn-dmu" id="saveAllSettingsBtn">
                <i class="fas fa-save me-1"></i> Save All Settings
            </button>
        </div>
    </div>

    <%-- Server‑side messages --%>
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success alert-dismissible fade show" role="alert" aria-live="polite">
            <i class="fas fa-check-circle" aria-hidden="true"></i> <c:out value="${successMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="polite">
            <i class="fas fa-exclamation-circle" aria-hidden="true"></i> <c:out value="${errorMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <form id="settingsForm" method="post" action="${ctx}/admin/settings" novalidate autocomplete="off">
        <%-- CSRF token – always required --%>
        <input type="hidden" name="_csrf" value="${fn:escapeXml(sessionScope.csrfToken)}">

        <!-- ==================== TABS NAVIGATION ==================== -->
        <ul class="nav nav-tabs" id="settingsTab" role="tablist">
            <li class="nav-item" role="presentation">
                <button class="nav-link active" id="general-tab" data-bs-toggle="tab"
                        data-bs-target="#general" type="button" role="tab"
                        aria-controls="general" aria-selected="true">
                    <i class="fas fa-university me-1"></i> General
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="security-tab" data-bs-toggle="tab"
                        data-bs-target="#security" type="button" role="tab"
                        aria-controls="security" aria-selected="false">
                    <i class="fas fa-shield-alt me-1"></i> Security
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="email-tab" data-bs-toggle="tab"
                        data-bs-target="#email" type="button" role="tab"
                        aria-controls="email" aria-selected="false">
                    <i class="fas fa-envelope me-1"></i> Email
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="backup-tab" data-bs-toggle="tab"
                        data-bs-target="#backup" type="button" role="tab"
                        aria-controls="backup" aria-selected="false">
                    <i class="fas fa-database me-1"></i> Backup
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="notifications-tab" data-bs-toggle="tab"
                        data-bs-target="#notifications" type="button" role="tab"
                        aria-controls="notifications" aria-selected="false">
                    <i class="fas fa-bell me-1"></i> Notifications
                </button>
            </li>
            <li class="nav-item" role="presentation">
                <button class="nav-link" id="audit-tab" data-bs-toggle="tab"
                        data-bs-target="#audit" type="button" role="tab"
                        aria-controls="audit" aria-selected="false">
                    <i class="fas fa-history me-1"></i> Audit
                </button>
            </li>
        </ul>

        <!-- ==================== TAB PANES ==================== -->
        <div class="tab-content border border-top-0 rounded-bottom bg-white p-3">

            <!-- GENERAL TAB -->
            <div class="tab-pane fade show active" id="general" role="tabpanel" aria-labelledby="general-tab">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="universityName" class="form-label">University Name</label>
                        <input type="text" class="form-control" id="universityName" name="universityName"
                               value="<c:out value='${systemSettings["university.name"]}'/>" maxlength="100">
                    </div>
                    <div class="col-md-6">
                        <label for="systemTimezone" class="form-label">Timezone</label>
                        <select class="form-select" id="systemTimezone" name="systemTimezone">
                            <option value="Africa/Addis_Ababa" ${systemSettings['system.timezone'] eq 'Africa/Addis_Ababa' ? 'selected' : ''}>Africa/Addis Ababa (GMT+3)</option>
                            <option value="Africa/Nairobi" ${systemSettings['system.timezone'] eq 'Africa/Nairobi' ? 'selected' : ''}>Africa/Nairobi (GMT+3)</option>
                            <option value="UTC" ${systemSettings['system.timezone'] eq 'UTC' ? 'selected' : ''}>UTC</option>
                            <option value="America/New_York" ${systemSettings['system.timezone'] eq 'America/New_York' ? 'selected' : ''}>America/New York (EST)</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label for="defaultLanguage" class="form-label">Default Language</label>
                        <select class="form-select" id="defaultLanguage" name="defaultLanguage">
                            <option value="en" ${systemSettings['system.language'] eq 'en' ? 'selected' : ''}>English</option>
                            <option value="am" ${systemSettings['system.language'] eq 'am' ? 'selected' : ''}>Amharic</option>
                        </select>
                    </div>
                    <div class="col-md-6">
                        <label for="logoUrl" class="form-label">Logo URL (optional)</label>
                        <input type="url" class="form-control" id="logoUrl" name="logoUrl"
                               value="<c:out value='${systemSettings["university.logo.url"]}'/>">
                    </div>
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="maintenanceMode" name="maintenanceMode"
                                   value="true"
                                   <c:if test="${systemSettings['system.maintenance.mode']}">checked</c:if>>
                            <label class="form-check-label" for="maintenanceMode">
                                <strong>Enable Maintenance Mode</strong> (blocks non‑admin access)
                            </label>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="general">
                            <i class="fas fa-save me-1"></i> Save General
                        </button>
                    </div>
                </div>
            </div>

            <!-- SECURITY TAB -->
            <div class="tab-pane fade" id="security" role="tabpanel" aria-labelledby="security-tab">
                <div class="row g-3">
                    <div class="col-md-4">
                        <label for="sessionTimeout" class="form-label">Session Timeout (minutes)</label>
                        <input type="number" class="form-control" id="sessionTimeout" name="sessionTimeout"
                               min="5" max="1440"
                               value="<c:out value='${systemSettings["security.session.timeout"]}'/>">
                    </div>
                    <div class="col-md-4">
                        <label for="maxFailedAttempts" class="form-label">Max Failed Login Attempts</label>
                        <input type="number" class="form-control" id="maxFailedAttempts" name="maxFailedAttempts"
                               min="1" max="20"
                               value="<c:out value='${systemSettings["security.lockout.threshold"]}'/>">
                    </div>
                    <div class="col-md-4">
                        <label for="lockoutDuration" class="form-label">Account Lockout Duration (min)</label>
                        <input type="number" class="form-control" id="lockoutDuration" name="lockoutDuration"
                               min="1" max="1440"
                               value="<c:out value='${systemSettings["security.lockout.duration"]}'/>">
                    </div>
                    <div class="col-md-4">
                        <label for="passwordMinLength" class="form-label">Min Password Length</label>
                        <input type="number" class="form-control" id="passwordMinLength" name="passwordMinLength"
                               min="6" max="64"
                               value="<c:out value='${systemSettings["password.min.length"]}'/>">
                    </div>
                    <div class="col-md-4">
                        <label for="passwordHistorySize" class="form-label">Password History Size</label>
                        <input type="number" class="form-control" id="passwordHistorySize" name="passwordHistorySize"
                               min="0" max="50"
                               value="<c:out value='${systemSettings["password.history.size"]}'/>">
                    </div>
                    <div class="col-md-4">
                        <label class="form-label d-block">Password Complexity</label>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="checkbox" id="requireUppercase" name="requireUppercase"
                                   value="true"
                                   <c:if test="${systemSettings['password.require.uppercase']}">checked</c:if>>
                            <label class="form-check-label" for="requireUppercase">Uppercase</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="checkbox" id="requireLowercase" name="requireLowercase"
                                   value="true"
                                   <c:if test="${systemSettings['password.require.lowercase']}">checked</c:if>>
                            <label class="form-check-label" for="requireLowercase">Lowercase</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="checkbox" id="requireDigit" name="requireDigit"
                                   value="true"
                                   <c:if test="${systemSettings['password.require.digit']}">checked</c:if>>
                            <label class="form-check-label" for="requireDigit">Digit</label>
                        </div>
                        <div class="form-check form-check-inline">
                            <input class="form-check-input" type="checkbox" id="requireSpecial" name="requireSpecial"
                                   value="true"
                                   <c:if test="${systemSettings['password.require.special']}">checked</c:if>>
                            <label class="form-check-label" for="requireSpecial">Special char</label>
                        </div>
                    </div>
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="enable2FA" name="enable2FA"
                                   value="true"
                                   <c:if test="${systemSettings['security.2fa.enabled']}">checked</c:if>>
                            <label class="form-check-label" for="enable2FA">
                                <strong>Enable Two‑Factor Authentication (2FA)</strong> for all admin accounts
                            </label>
                        </div>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Rate Limiting</label>
                        <div class="row g-2">
                            <div class="col-md-4">
                                <input type="number" class="form-control" name="loginRateLimit"
                                       placeholder="Login requests/min"
                                       value="<c:out value='${systemSettings["rate.limit.login"]}'/>">
                            </div>
                            <div class="col-md-4">
                                <input type="number" class="form-control" name="apiRateLimit"
                                       placeholder="API requests/min"
                                       value="<c:out value='${systemSettings["rate.limit.api"]}'/>">
                            </div>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="security">
                            <i class="fas fa-save me-1"></i> Save Security
                        </button>
                    </div>
                </div>
            </div>

            <!-- EMAIL TAB -->
            <div class="tab-pane fade" id="email" role="tabpanel" aria-labelledby="email-tab">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="smtpHost" class="form-label">SMTP Host</label>
                        <input type="text" class="form-control" id="smtpHost" name="smtpHost"
                               value="<c:out value='${systemSettings["mail.smtp.host"]}'/>">
                    </div>
                    <div class="col-md-3">
                        <label for="smtpPort" class="form-label">SMTP Port</label>
                        <input type="number" class="form-control" id="smtpPort" name="smtpPort"
                               min="1" max="65535"
                               value="<c:out value='${systemSettings["mail.smtp.port"]}'/>">
                    </div>
                    <div class="col-md-3">
                        <label for="smtpUsername" class="form-label">Username</label>
                        <input type="text" class="form-control" id="smtpUsername" name="smtpUsername"
                               value="<c:out value='${systemSettings["mail.username"]}'/>">
                    </div>
                    <div class="col-md-6">
                        <label for="smtpPassword" class="form-label">Password</label>
                        <input type="password" class="form-control" id="smtpPassword" name="smtpPassword"
                               placeholder="Leave blank to keep current"
                               autocomplete="new-password">
                    </div>
                    <div class="col-md-6">
                        <label for="defaultFromAddress" class="form-label">Default From Address</label>
                        <input type="email" class="form-control" id="defaultFromAddress" name="defaultFromAddress"
                               value="<c:out value='${systemSettings["mail.default.from"]}'/>">
                    </div>
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="smtpAuth" name="smtpAuth"
                                   value="true"
                                   <c:if test="${systemSettings['mail.smtp.auth']}">checked</c:if>>
                            <label class="form-check-label" for="smtpAuth">Use SMTP Authentication</label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="smtpTls" name="smtpTls"
                                   value="true"
                                   <c:if test="${systemSettings['mail.smtp.starttls.enable']}">checked</c:if>>
                            <label class="form-check-label" for="smtpTls">Enable STARTTLS</label>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-secondary me-2" id="testEmailBtn">
                            <i class="fas fa-paper-plane me-1"></i> Test Email
                        </button>
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="email">
                            <i class="fas fa-save me-1"></i> Save Email
                        </button>
                    </div>
                    <div id="testEmailResult" class="col-12 small mt-2"></div>
                </div>
            </div>

            <!-- BACKUP TAB -->
            <div class="tab-pane fade" id="backup" role="tabpanel" aria-labelledby="backup-tab">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="backupDir" class="form-label">Backup Directory</label>
                        <input type="text" class="form-control" id="backupDir" name="backupDir"
                               value="<c:out value='${systemSettings["db.backup.dir"]}'/>">
                    </div>
                    <div class="col-md-3">
                        <label for="backupRetentionDays" class="form-label">Retention (days)</label>
                        <input type="number" class="form-control" id="backupRetentionDays" name="backupRetentionDays"
                               min="1" max="365"
                               value="<c:out value='${systemSettings["db.backup.retention.days"]}'/>">
                    </div>
                    <div class="col-md-3">
                        <label for="backupMaxCount" class="form-label">Max Backups</label>
                        <input type="number" class="form-control" id="backupMaxCount" name="backupMaxCount"
                               min="1" max="100"
                               value="<c:out value='${systemSettings["db.backup.retention.max.count"]}'/>">
                    </div>
                    <div class="col-md-6">
                        <label for="backupSchedule" class="form-label">Backup Schedule (cron or time)</label>
                        <input type="text" class="form-control" id="backupSchedule" name="backupSchedule"
                               placeholder="e.g., 02:00"
                               value="<c:out value='${systemSettings["db.backup.schedule"]}'/>">
                    </div>
                    <div class="col-12">
                        <div class="d-flex gap-2">
                            <button type="button" class="btn btn-outline-primary" id="createBackupBtn">
                                <i class="fas fa-cloud-upload-alt me-1"></i> Create Backup Now
                            </button>
                            <span id="backupStatus" class="small text-muted align-self-center">
                                <c:if test="${not empty lastBackupTime}">
                                    Last backup: <c:out value="${lastBackupTime}"/> –
                                    <c:choose>
                                        <c:when test="${lastBackupSuccess}">
                                            <span class="text-success">SUCCESS</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-danger">FAILED</span>
                                        </c:otherwise>
                                    </c:choose>
                                </c:if>
                            </span>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="backup">
                            <i class="fas fa-save me-1"></i> Save Backup
                        </button>
                    </div>
                </div>
            </div>

            <!-- NOTIFICATIONS TAB -->
            <div class="tab-pane fade" id="notifications" role="tabpanel" aria-labelledby="notifications-tab">
                <div class="row g-3">
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="notifyEnrollment" name="notifyEnrollment"
                                   value="true"
                                   <c:if test="${systemSettings['notification.enrollment']}">checked</c:if>>
                            <label class="form-check-label" for="notifyEnrollment">
                                Send enrollment confirmation notifications
                            </label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="notifyGrade" name="notifyGrade"
                                   value="true"
                                   <c:if test="${systemSettings['notification.grade']}">checked</c:if>>
                            <label class="form-check-label" for="notifyGrade">
                                Send grade notification to students
                            </label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="notifyAnnouncement" name="notifyAnnouncement"
                                   value="true"
                                   <c:if test="${systemSettings['notification.announcement']}">checked</c:if>>
                            <label class="form-check-label" for="notifyAnnouncement">
                                Send email copies for all announcements
                            </label>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="notifications">
                            <i class="fas fa-save me-1"></i> Save Notifications
                        </button>
                    </div>
                </div>
            </div>

            <!-- AUDIT TAB -->
            <div class="tab-pane fade" id="audit" role="tabpanel" aria-labelledby="audit-tab">
                <div class="row g-3">
                    <div class="col-md-6">
                        <label for="auditRetentionDays" class="form-label">Audit Log Retention (days)</label>
                        <input type="number" class="form-control" id="auditRetentionDays" name="auditRetentionDays"
                               min="30" max="3650"
                               value="<c:out value='${systemSettings["audit.retention.days"]}'/>">
                    </div>
                    <div class="col-12">
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="auditLogin" name="auditLogin"
                                   value="true"
                                   <c:if test="${systemSettings['audit.login']}">checked</c:if>>
                            <label class="form-check-label" for="auditLogin">Log all login attempts</label>
                        </div>
                        <div class="form-check">
                            <input class="form-check-input" type="checkbox" id="auditUserChanges" name="auditUserChanges"
                                   value="true"
                                   <c:if test="${systemSettings['audit.user.changes']}">checked</c:if>>
                            <label class="form-check-label" for="auditUserChanges">Log user profile changes</label>
                        </div>
                    </div>
                    <div class="col-12 text-end">
                        <button type="button" class="btn btn-outline-primary section-save-btn" data-section="audit">
                            <i class="fas fa-save me-1"></i> Save Audit
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Save all settings button
        document.getElementById('saveAllSettingsBtn').addEventListener('click', function() {
            if (confirm('Are you sure you want to save ALL system settings? This may affect all users.')) {
                document.getElementById('settingsForm').submit();
            }
        });

        // Restore defaults button
        document.getElementById('restoreDefaultsBtn').addEventListener('click', function() {
            if (confirm('This will reset all settings to their factory defaults. This cannot be undone. Continue?')) {
                // Add a hidden field to indicate restore
                var form = document.getElementById('settingsForm');
                var actionInput = document.createElement('input');
                actionInput.type = 'hidden';
                actionInput.name = 'action';
                actionInput.value = 'restoreDefaults';
                form.appendChild(actionInput);
                form.submit();
            }
        });

        // Section‑wise save buttons
        document.querySelectorAll('.section-save-btn').forEach(function(btn) {
            btn.addEventListener('click', function() {
                var section = this.getAttribute('data-section');
                if (confirm('Save the ' + section + ' settings? Changes will take effect immediately.')) {
                    // Temporarily add a hidden field to indicate which section to save
                    var form = document.getElementById('settingsForm');
                    var sectionInput = document.createElement('input');
                    sectionInput.type = 'hidden';
                    sectionInput.name = 'saveSection';
                    sectionInput.value = section;
                    form.appendChild(sectionInput);
                    form.submit();
                }
            });
        });

        // Test Email button – uses DMU.apiFetch (from main.js)
        document.getElementById('testEmailBtn').addEventListener('click', function() {
            var resultDiv = document.getElementById('testEmailResult');
            resultDiv.textContent = 'Testing…';
            resultDiv.className = 'small mt-2 text-info';
            DMU.apiFetch('${ctx}/admin/settings/test-email', {
                method: 'POST',
                headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
                body: new URLSearchParams(new FormData(document.getElementById('settingsForm'))).toString(),
                timeout: 15000
            })
            .then(function(resp) { return resp.json(); })
            .then(function(data) {
                if (data.success) {
                    resultDiv.textContent = 'Email sent successfully!';
                    resultDiv.className = 'small mt-2 text-success';
                } else {
                    resultDiv.textContent = 'Error: ' + (data.message || 'Unknown');
                    resultDiv.className = 'small mt-2 text-danger';
                }
            })
            .catch(function(err) {
                resultDiv.textContent = 'Connection failed: ' + err.message;
                resultDiv.className = 'small mt-2 text-danger';
            });
        });

        // Create Backup Now button
        document.getElementById('createBackupBtn').addEventListener('click', function() {
            var statusEl = document.getElementById('backupStatus');
            statusEl.textContent = 'Creating backup…';
            statusEl.className = 'small text-muted align-self-center';
            DMU.apiFetch('${ctx}/admin/backup/create', {
                method: 'POST',
                timeout: 60000
            })
            .then(function(resp) { return resp.json(); })
            .then(function(data) {
                if (data.success) {
                    statusEl.innerHTML = 'Last backup: ' + data.time + ' – <span class="text-success">SUCCESS</span>';
                } else {
                    statusEl.innerHTML = 'Last backup failed: ' + (data.message || '');
                }
            })
            .catch(function() {
                statusEl.textContent = 'Backup request failed.';
            });
        });
    });
</script>