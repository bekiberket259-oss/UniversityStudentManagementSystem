<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="markAttendance" scope="request"/>
<c:set var="pageTitle" value="Mark Attendance" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-calendar-check me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <a href="${ctx}/attendance/report" class="btn btn-outline-dmu btn-sm">
            <i class="fas fa-chart-bar me-1"></i> View Report
        </a>
    </div>

    <%-- Toast container for non‑blocking notifications --%>
    <div class="toast-container position-fixed top-0 end-0 p-3" aria-live="polite" aria-atomic="true">
        <div id="infoToast" class="toast align-items-center text-bg-info border-0" role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body" id="infoToastBody"></div>
                <button type="button" class="btn-close me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    </div>

    <%-- Server‑side messages --%>
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle" aria-hidden="true"></i> <c:out value="${successMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle" aria-hidden="true"></i> <c:out value="${errorMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <%-- Authorization – backend must enforce; UI just hides form --%>
    <c:if test="${sessionScope.role eq 'INSTRUCTOR' or sessionScope.role eq 'ADMIN'}">

        <!-- Selection Form -->
        <div class="card mb-3">
            <div class="card-body">
                <form id="selectionForm" class="row g-2 align-items-end">
                    <div class="col-12 col-md-4">
                        <label for="courseOfferingId" class="form-label small fw-semibold">Course Offering</label>
                        <select id="courseOfferingId" name="courseOfferingId" class="form-select" required>
                            <option value="">-- Select Course --</option>
                            <c:forEach var="co" items="${courseOfferings}">
                                <option value="<c:out value='${co.id}'/>">
                                    <c:out value="${co.courseCode}"/> – <c:out value="${co.courseTitle}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="col-12 col-md-3">
                        <label for="attendanceDate" class="form-label small fw-semibold">Date</label>
                        <input type="date" id="attendanceDate" name="date" class="form-control"
                               value="<c:out value='${param.date}'/>" max="${today}" required>
                    </div>
                    <div class="col-12 col-md-2 d-flex align-items-end">
                        <button type="button" id="loadStudentsBtn" class="btn btn-dmu btn-sm w-100">
                            <i class="fas fa-search me-1"></i> Load Students
                        </button>
                    </div>
                </form>
            </div>
        </div>

        <!-- Attendance Marking Form (initially hidden) -->
        <div id="attendanceFormContainer" class="d-none">
            <div class="card">
                <div class="card-header d-flex justify-content-between align-items-center">
                    <h6 class="mb-0"><i class="fas fa-user-check me-2"></i>Mark Attendance</h6>
                    <div>
                        <span id="studentCount" class="badge bg-primary me-2"></span>
                        <button type="button" class="btn btn-outline-secondary btn-sm" id="markAllPresentBtn">
                            <i class="fas fa-user-check me-1"></i> Mark All Present
                        </button>
                    </div>
                </div>
                <div class="card-body p-0">
                    <form id="attendanceForm" method="post" action="${ctx}/attendance/mark">
                        <%-- CSRF token --%>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="courseOfferingId" id="hiddenOfferingId">
                        <input type="hidden" name="date" id="hiddenDate">

                        <div class="table-responsive">
                            <table class="table table-striped table-hover mb-0">
                                <thead class="table-dark">
                                    <tr>
                                        <th scope="col">#</th>
                                        <th scope="col">Student ID</th>
                                        <th scope="col">Full Name</th>
                                        <th scope="col">Registration Number</th>
                                        <th scope="col">Status</th>
                                        <th scope="col">Remarks</th>
                                    </tr>
                                </thead>
                                <tbody id="studentTableBody">
                                    <!-- Filled dynamically -->
                                </tbody>
                            </table>
                        </div>

                        <div class="p-3 text-end">
                            <button type="submit" class="btn btn-dmu" id="submitAttendanceBtn">
                                <i class="fas fa-save me-1"></i> Save Attendance
                            </button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </c:if>

    <%-- Unauthorized message --%>
    <c:if test="${sessionScope.role ne 'INSTRUCTOR' and sessionScope.role ne 'ADMIN'}">
        <div class="alert alert-danger" role="alert">
            <i class="fas fa-lock"></i> You do not have permission to mark attendance.
        </div>
    </c:if>
</div>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const loadBtn = document.getElementById('loadStudentsBtn');
        const container = document.getElementById('attendanceFormContainer');
        const tableBody = document.getElementById('studentTableBody');
        const offeringSelect = document.getElementById('courseOfferingId');
        const dateInput = document.getElementById('attendanceDate');
        const hiddenOffering = document.getElementById('hiddenOfferingId');
        const hiddenDate = document.getElementById('hiddenDate');
        const studentCountBadge = document.getElementById('studentCount');
        const infoToastEl = document.getElementById('infoToast');
        const infoToast = new bootstrap.Toast(infoToastEl, { delay: 4000 });
        const ctx = '${ctx}';

        function showToast(message, type) {
            const body = document.getElementById('infoToastBody');
            body.textContent = message;
            infoToastEl.className = 'toast align-items-center text-bg-' + type + ' border-0';
            infoToast.show();
        }

        // Load students
        loadBtn.addEventListener('click', function () {
            const offeringId = offeringSelect.value;
            const date = dateInput.value;

            if (!offeringId || !date) {
                showToast('Please select a course offering and a date.', 'warning');
                return;
            }

            // Disable button, show loading state
            loadBtn.disabled = true;
            loadBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Loading...';
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center py-4"><div class="loading-spinner mx-auto"></div><p class="text-muted mb-0 mt-2">Loading students…</p></td></tr>';
            container.classList.remove('d-none');

            const url = ctx + '/api/attendance/students?courseOfferingId=' + encodeURIComponent(offeringId);

            fetch(url, {
                method: 'GET',
                credentials: 'same-origin',
                headers: { 'Accept': 'application/json' }
            })
            .then(resp => {
                if (resp.status === 401) {
                    window.location.href = ctx + '/login';
                    return;
                }
                if (resp.status === 403) {
                    throw new Error('You are not authorised to view these students.');
                }
                if (!resp.ok) throw new Error('Failed to fetch students (HTTP ' + resp.status + ')');
                return resp.json();
            })
            .then(data => {
                buildStudentTable(data);
                hiddenOffering.value = offeringId;
                hiddenDate.value = date;
                studentCountBadge.textContent = data.length + ' students';
            })
            .catch(err => {
                tableBody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-danger">' + err.message + '</td></tr>';
                showToast(err.message, 'danger');
            })
            .finally(() => {
                loadBtn.disabled = false;
                loadBtn.innerHTML = '<i class="fas fa-search me-1"></i> Load Students';
            });
        });

        // Build student rows
        function buildStudentTable(students) {
            if (!students || students.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="6" class="text-center py-4 text-muted">No enrolled students found for this course offering.</td></tr>';
                return;
            }

            let html = '';
            students.forEach((student, index) => {
                html += '<tr>';
                html += '<td>' + (index + 1) + '</td>';
                html += '<td>' + escapeHtml(student.studentId) + '</td>';
                html += '<td>' + escapeHtml(student.fullName) + '</td>';
                html += '<td>' + escapeHtml(student.registrationNumber) + '</td>';
                html += '<td>';
                html += '<select class="form-select form-select-sm status-select" name="status_' + student.studentId + '">';
                html += '<option value="PRESENT" ' + (student.currentStatus === 'PRESENT' ? 'selected' : '') + '>Present</option>';
                html += '<option value="ABSENT" '  + (student.currentStatus === 'ABSENT'  ? 'selected' : '') + '>Absent</option>';
                html += '<option value="LATE" '    + (student.currentStatus === 'LATE'    ? 'selected' : '') + '>Late</option>';
                html += '</select>';
                html += '</td>';
                html += '<td>';
                html += '<input type="text" class="form-control form-control-sm" name="remarks_' + student.studentId + '" value="' + escapeHtml(student.remarks || '') + '" maxlength="255">';
                html += '</td>';
                html += '</tr>';
            });
            tableBody.innerHTML = html;
        }

        // Mark all present
        document.getElementById('markAllPresentBtn').addEventListener('click', function () {
            document.querySelectorAll('.status-select').forEach(select => {
                select.value = 'PRESENT';
            });
        });

        // Form submission – prevent empty saves
        document.getElementById('attendanceForm').addEventListener('submit', function (e) {
            const rows = tableBody.querySelectorAll('tr');
            if (rows.length === 0 || rows[0].querySelector('td[colspan]')) {
                e.preventDefault();
                showToast('No students to save attendance for.', 'warning');
            }
        });

        function escapeHtml(text) {
            var div = document.createElement('div');
            div.appendChild(document.createTextNode(text));
            return div.innerHTML;
        }
    });
</script>