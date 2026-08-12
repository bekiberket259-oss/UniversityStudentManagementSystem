<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="adminAnnouncement" scope="request"/>
<c:set var="pageTitle" value="Send Announcement" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-bullhorn me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <a href="${ctx}/admin/announcements" class="btn btn-outline-dmu btn-sm">
            <i class="fas fa-history me-1"></i> View Sent
        </a>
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

    <%-- Authorization check (already done by filter, but displayed for safety) --%>
    <c:if test="${not announcementAllowed}">
        <div class="alert alert-danger" role="alert">
            <i class="fas fa-lock"></i> You do not have permission to send announcements.
        </div>
    </c:if>

    <c:if test="${announcementAllowed}">
        <div class="row">
            <!-- Compose Form -->
            <div class="col-12 col-lg-7">
                <div class="card">
                    <div class="card-header">
                        <h6 class="mb-0"><i class="fas fa-pen me-2" aria-hidden="true"></i>Compose Announcement</h6>
                    </div>
                    <div class="card-body">
                        <form id="announcementForm" method="post" action="${ctx}/admin/announcement"
                              novalidate autocomplete="off">
                            <%-- CSRF token – always present; server rejects if missing or invalid --%>
                            <input type="hidden" name="_csrf"
                                   value="${fn:escapeXml(sessionScope.csrfToken)}">

                            <!-- Subject -->
                            <div class="mb-3">
                                <label for="subject" class="form-label fw-semibold">
                                    Subject <span class="text-danger">*</span>
                                </label>
                                <input type="text" class="form-control" id="subject" name="subject"
                                       placeholder="Brief subject of the announcement"
                                       maxlength="200" required
                                       value="<c:out value='${announcementForm.subject}'/>"
                                       aria-describedby="subjectHelp">
                                <div id="subjectHelp" class="form-text">Maximum 200 characters.</div>
                                <div class="invalid-feedback">Please enter a subject.</div>
                            </div>

                            <!-- Announcement Type & Priority -->
                            <div class="row g-2 mb-3">
                                <div class="col-md-6">
                                    <label for="announcementType" class="form-label fw-semibold">Type</label>
                                    <select class="form-select" id="announcementType" name="announcementType">
                                        <option value="GENERAL" ${announcementForm.announcementType eq 'GENERAL' ? 'selected' : ''}>General</option>
                                        <option value="ACADEMIC" ${announcementForm.announcementType eq 'ACADEMIC' ? 'selected' : ''}>Academic</option>
                                        <option value="EXAM" ${announcementForm.announcementType eq 'EXAM' ? 'selected' : ''}>Exam</option>
                                        <option value="REGISTRATION" ${announcementForm.announcementType eq 'REGISTRATION' ? 'selected' : ''}>Registration</option>
                                        <option value="EMERGENCY" ${announcementForm.announcementType eq 'EMERGENCY' ? 'selected' : ''}>Emergency</option>
                                        <option value="EVENT" ${announcementForm.announcementType eq 'EVENT' ? 'selected' : ''}>Event</option>
                                        <option value="MAINTENANCE" ${announcementForm.announcementType eq 'MAINTENANCE' ? 'selected' : ''}>Maintenance</option>
                                    </select>
                                </div>
                                <div class="col-md-6">
                                    <label for="priority" class="form-label fw-semibold">Priority</label>
                                    <select class="form-select" id="priority" name="priority">
                                        <option value="LOW" ${announcementForm.priority eq 'LOW' ? 'selected' : ''}>Low</option>
                                        <option value="NORMAL" ${announcementForm.priority eq 'NORMAL' ? 'selected' : ''}>Normal</option>
                                        <option value="HIGH" ${announcementForm.priority eq 'HIGH' ? 'selected' : ''}>High</option>
                                        <option value="URGENT" ${announcementForm.priority eq 'URGENT' ? 'selected' : ''}>Urgent</option>
                                    </select>
                                </div>
                            </div>

                            <!-- Recipient Selection with estimated counts -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold">
                                    Recipients <span class="text-danger">*</span>
                                </label>
                                <div class="row g-2">
                                    <c:forEach var="opt" items="${recipientOptions}">
                                        <div class="col-6 col-md-4">
                                            <div class="form-check card border p-3 recipient-card"
                                                 data-recipient="<c:out value='${opt.value}'/>"
                                                 data-count="<c:out value='${opt.count}'/>">
                                                <input class="form-check-input" type="radio"
                                                       name="recipients" id="rec_${opt.value}"
                                                       value="<c:out value='${opt.value}'/>"
                                                       ${announcementForm.recipients eq opt.value ? 'checked' : ''}>
                                                <label class="form-check-label" for="rec_${opt.value}">
                                                    <i class="<c:out value='${opt.icon}'/> me-1"></i>
                                                    <strong><c:out value="${opt.label}"/></strong>
                                                    <br>
                                                    <small class="text-muted"><c:out value="${opt.count}"/> recipients</small>
                                                </label>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>

                            <!-- Department / Campus dynamic selectors -->
                            <div class="mb-3 d-none" id="departmentSelector">
                                <label for="departmentId" class="form-label fw-semibold">Select Department</label>
                                <select class="form-select" id="departmentId" name="departmentId">
                                    <option value="">-- Choose --</option>
                                    <c:forEach var="dept" items="${departments}">
                                        <option value="${dept.id}" ${announcementForm.departmentId eq dept.id ? 'selected' : ''}>
                                            <c:out value="${dept.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="mb-3 d-none" id="campusSelector">
                                <label for="campusId" class="form-label fw-semibold">Select Campus</label>
                                <select class="form-select" id="campusId" name="campusId">
                                    <option value="">-- Choose --</option>
                                    <c:forEach var="camp" items="${campuses}">
                                        <option value="${camp.id}" ${announcementForm.campusId eq camp.id ? 'selected' : ''}>
                                            <c:out value="${camp.name}"/>
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>

                            <!-- Message -->
                            <div class="mb-3">
                                <label for="message" class="form-label fw-semibold">
                                    Message <span class="text-danger">*</span>
                                </label>
                                <textarea class="form-control" id="message" name="message"
                                          rows="8" placeholder="Write your announcement..."
                                          maxlength="5000" required
                                          aria-describedby="messageHelp"><c:out value="${announcementForm.message}"/></textarea>
                                <div class="d-flex justify-content-between">
                                    <div id="messageHelp" class="form-text">Maximum 5000 characters.</div>
                                    <small class="text-muted"><span id="charCount">0</span> / 5000</small>
                                </div>
                                <div class="invalid-feedback">Please write a message.</div>
                            </div>

                            <!-- Delivery options -->
                            <div class="row g-2 mb-3">
                                <div class="col-md-6">
                                    <div class="form-check">
                                        <input class="form-check-input" type="checkbox" id="sendInApp"
                                               name="sendInApp" value="true"
                                               ${announcementForm.sendInApp ? 'checked' : ''}>
                                        <label class="form-check-label" for="sendInApp">
                                            <i class="fas fa-bell me-1"></i> In‑app notification
                                        </label>
                                    </div>
                                </div>
                                <div class="col-md-6">
                                    <div class="form-check">
                                        <input class="form-check-input" type="checkbox" id="sendEmail"
                                               name="sendEmail" value="true"
                                               ${announcementForm.sendEmail ? 'checked' : ''}>
                                        <label class="form-check-label" for="sendEmail">
                                            <i class="fas fa-envelope me-1"></i> Also send as email
                                        </label>
                                    </div>
                                </div>
                            </div>

                            <!-- Scheduling (basic) -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold">Delivery</label>
                                <div class="form-check">
                                    <input class="form-check-input" type="radio" name="deliveryOption"
                                           id="deliverNow" value="NOW"
                                           ${announcementForm.deliveryOption eq 'NOW' ? 'checked' : ''} checked>
                                    <label class="form-check-label" for="deliverNow">Send immediately</label>
                                </div>
                                <div class="form-check">
                                    <input class="form-check-input" type="radio" name="deliveryOption"
                                           id="deliverSchedule" value="SCHEDULE"
                                           ${announcementForm.deliveryOption eq 'SCHEDULE' ? 'checked' : ''}>
                                    <label class="form-check-label" for="deliverSchedule">Schedule for later</label>
                                </div>
                                <div class="row g-2 mt-1" id="scheduleFields"
                                     style="${announcementForm.deliveryOption eq 'SCHEDULE' ? '' : 'display:none'}">
                                    <div class="col-sm-6">
                                        <input type="date" class="form-control" name="scheduledDate"
                                               min="${currentDate}" value="<c:out value='${announcementForm.scheduledDate}'/>">
                                    </div>
                                    <div class="col-sm-6">
                                        <input type="time" class="form-control" name="scheduledTime"
                                               value="<c:out value='${announcementForm.scheduledTime}'/>">
                                    </div>
                                </div>
                            </div>

                            <!-- Action buttons -->
                            <div class="d-flex justify-content-between align-items-center">
                                <button type="button" class="btn btn-outline-secondary" id="previewBtn">
                                    <i class="fas fa-eye me-1"></i> Preview
                                </button>
                                <div>
                                    <button type="button" class="btn btn-outline-primary me-2" id="saveDraftBtn">
                                        <i class="fas fa-save me-1"></i> Save Draft
                                    </button>
                                    <button type="submit" class="btn btn-dmu" id="sendBtn">
                                        <i class="fas fa-paper-plane me-1"></i> Send
                                    </button>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Live Preview Panel -->
            <div class="col-12 col-lg-5 mt-3 mt-lg-0">
                <div class="card h-100">
                    <div class="card-header">
                        <h6 class="mb-0"><i class="fas fa-eye me-2" aria-hidden="true"></i>Preview</h6>
                    </div>
                    <div class="card-body" id="previewPanel">
                        <div class="text-muted text-center py-5">
                            <i class="fas fa-envelope-open fa-3x mb-3"></i>
                            <p>Announcement preview will appear here.</p>
                            <small>Fill in the subject and message and click <strong>Preview</strong>.</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <!-- Recent Announcements (with more details) -->
        <div class="card mt-3">
            <div class="card-header d-flex justify-content-between align-items-center">
                <h6 class="mb-0"><i class="fas fa-history me-2" aria-hidden="true"></i>Recent Announcements</h6>
                <a href="${ctx}/admin/announcements" class="btn btn-sm btn-link">View All</a>
            </div>
            <div class="card-body p-0">
                <div class="list-group list-group-flush">
                    <c:if test="${not empty recentAnnouncements}">
                        <c:forEach var="ann" items="${recentAnnouncements}">
                            <div class="list-group-item">
                                <div class="d-flex justify-content-between align-items-start">
                                    <div>
                                        <h6 class="mb-1">
                                            <c:if test="${ann.priority eq 'URGENT'}">
                                                <span class="badge bg-danger me-1">URGENT</span>
                                            </c:if>
                                            <c:if test="${ann.priority eq 'HIGH'}">
                                                <span class="badge bg-warning text-dark me-1">HIGH</span>
                                            </c:if>
                                            <c:out value="${ann.subject}"/>
                                        </h6>
                                        <p class="mb-1 small text-muted">
                                            <span class="badge bg-info me-1"><c:out value="${ann.type}"/></span>
                                            <i class="fas fa-user me-1"></i> <c:out value="${ann.createdBy}"/>
                                            <span class="mx-2">|</span>
                                            <i class="fas fa-calendar me-1"></i> <c:out value="${ann.sentDate}"/>
                                            <span class="mx-2">|</span>
                                            <i class="fas fa-users me-1"></i> <c:out value="${ann.recipientCount}"/> recipients
                                            <c:if test="${ann.emailSent}">
                                                <i class="fas fa-envelope ms-2" title="Email sent"></i>
                                            </c:if>
                                        </p>
                                    </div>
                                    <div class="text-end">
                                        <c:choose>
                                            <c:when test="${ann.status eq 'SENT'}">
                                                <span class="badge bg-success">Sent</span>
                                            </c:when>
                                            <c:when test="${ann.status eq 'SCHEDULED'}">
                                                <span class="badge bg-info">Scheduled</span>
                                            </c:when>
                                            <c:when test="${ann.status eq 'DRAFT'}">
                                                <span class="badge bg-secondary">Draft</span>
                                            </c:when>
                                        </c:choose>
                                        <br>
                                        <small class="text-muted">
                                            Delivered: <c:out value="${ann.deliveredCount}"/> / <c:out value="${ann.recipientCount}"/>
                                        </small>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:if>
                    <c:if test="${empty recentAnnouncements}">
                        <div class="list-group-item text-center text-muted py-4">
                            <i class="fas fa-inbox fa-2x mb-2"></i>
                            <p class="mb-0">No announcements have been sent yet.</p>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
    </c:if>
</div>

<%-- Confirmation Modal before sending --%>
<div class="modal fade" id="confirmSendModal" tabindex="-1" aria-labelledby="confirmModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header bg-dmu-blue text-white">
                <h5 class="modal-title" id="confirmModalLabel">
                    <i class="fas fa-exclamation-triangle me-2"></i>Confirm Sending
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="confirmModalBody">
                <!-- filled by JS -->
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-dmu" id="confirmSendBtn">
                    <i class="fas fa-paper-plane me-1"></i> Send Now
                </button>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<%-- External JS for this page (inline kept to a minimum) --%>
<script src="${ctx}/js/admin-announcement.js" defer></script>