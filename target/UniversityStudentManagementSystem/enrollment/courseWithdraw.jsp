<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Withdraw from Course - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container {
            max-width: 900px;
            margin: 30px auto;
        }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/student/dashboard">
                <i class="bi bi-mortarboard-fill"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/student/dashboard">
                            <i class="bi bi-speedometer2"></i> Dashboard
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/student/courses">
                            <i class="bi bi-book"></i> My Courses
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right"></i> Logout
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <!-- Main Content -->
    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-warning text-dark">
                <h4 class="mb-0"><i class="bi bi-box-arrow-left"></i> Withdraw from a Course</h4>
            </div>
            <div class="card-body">
                <!-- Flash Messages -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <i class="bi bi-exclamation-triangle"></i> <c:out value="${errorMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <p class="lead">Select a course you are currently enrolled in and wish to withdraw from.</p>
                <p class="text-muted">Please be aware that withdrawal may have academic consequences (e.g., a "W" grade, impact on full‑time status). Consult your advisor if you are unsure.</p>

                <!-- Enrollments Table -->
                <c:choose>
                    <c:when test="${empty enrollments}">
                        <div class="alert alert-info">
                            <i class="bi bi-info-circle"></i> You are not currently enrolled in any courses.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-bordered table-hover align-middle">
                                <thead class="table-dark">
                                    <tr>
                                        <th>Course Code</th>
                                        <th>Course Title</th>
                                        <th>Credits</th>
                                        <th>Enrollment Date</th>
                                        <th>Status</th>
                                        <th class="text-center">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${enrollments}" var="enr">
                                        <tr>
                                            <td><c:out value="${enr.courseCode}"/></td>
                                            <td><c:out value="${enr.courseTitle}"/></td>
                                            <td><c:out value="${enr.credits}"/></td>
                                            <td><c:out value="${enr.enrollmentDate}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${enr.status == 'ENROLLED'}">
                                                        <span class="badge bg-success">Active</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary"><c:out value="${enr.status}"/></span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center">
                                                <!-- Only show withdraw button if status is ENROLLED -->
                                                <c:if test="${enr.status == 'ENROLLED'}">
                                                    <button type="button" class="btn btn-sm btn-outline-danger"
                                                            data-bs-toggle="modal"
                                                            data-bs-target="#withdrawModal"
                                                            data-enrollment-id="${enr.id}"
                                                            data-course-code="${fn:escapeXml(enr.courseCode)}"
                                                            data-course-title="${fn:escapeXml(enr.courseTitle)}"
                                                            aria-label="Withdraw from ${fn:escapeXml(enr.courseCode)}">
                                                        <i class="bi bi-x-circle"></i> Withdraw
                                                    </button>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <!-- Withdrawal Confirmation Modal -->
    <div class="modal fade" id="withdrawModal" tabindex="-1" aria-labelledby="withdrawModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header bg-warning text-dark">
                    <h5 class="modal-title" id="withdrawModalLabel">Confirm Withdrawal</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <p>You are about to withdraw from:</p>
                    <p><strong id="modalCourseCode"></strong> – <span id="modalCourseTitle"></span></p>
                    <p class="text-muted small">This action may result in a "W" grade on your transcript and could affect your credit load. Please verify that the withdrawal deadline has not passed.</p>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                    <form id="withdrawForm" action="${pageContext.request.contextPath}/student/withdraw" method="post">
                        <input type="hidden" name="enrollmentId" id="modalEnrollmentId">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <button type="submit" class="btn btn-danger" id="confirmWithdrawBtn">
                            <i class="bi bi-check-lg"></i> Confirm Withdrawal
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <!-- Footer (consider moving to a shared layout in the future) -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <script>
        // Populate modal with data attributes from the clicked button
        const withdrawModal = document.getElementById('withdrawModal');
        withdrawModal.addEventListener('show.bs.modal', function (event) {
            const button = event.relatedTarget;
            const enrollmentId = button.getAttribute('data-enrollment-id');
            const courseCode = button.getAttribute('data-course-code');
            const courseTitle = button.getAttribute('data-course-title');

            document.getElementById('modalEnrollmentId').value = enrollmentId;
            document.getElementById('modalCourseCode').textContent = courseCode;
            document.getElementById('modalCourseTitle').textContent = courseTitle;
        });

        // Prevent double submission
        const withdrawForm = document.getElementById('withdrawForm');
        const confirmBtn = document.getElementById('confirmWithdrawBtn');
        withdrawForm.addEventListener('submit', function(e) {
            confirmBtn.disabled = true;
            confirmBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Processing...';
        });
    </script>
</body>
</html>