<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enrollment History - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .table-hover tbody tr:hover { background-color: #f8f9fa; }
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

    <div class="container mt-4">
        <h2 class="mb-3"><i class="bi bi-clock-history"></i> Enrollment History</h2>

        <!-- Filter / Search (UI only; backend must handle) -->
        <form class="row g-3 mb-4" method="get" action="${pageContext.request.contextPath}/student/enrollment-history">
            <div class="col-md-3">
                <input type="text" class="form-control" name="search" placeholder="Search course..."
                       value="${fn:escapeXml(param.search)}">
            </div>
            <div class="col-md-2">
                <select class="form-select" name="status">
                    <option value="">All Statuses</option>
                    <option value="ENROLLED"  ${param.status == 'ENROLLED'  ? 'selected' : ''}>Active</option>
                    <option value="COMPLETED" ${param.status == 'COMPLETED' ? 'selected' : ''}>Completed</option>
                    <option value="DROPPED"   ${param.status == 'DROPPED'   ? 'selected' : ''}>Dropped</option>
                    <option value="WITHDRAWN" ${param.status == 'WITHDRAWN' ? 'selected' : ''}>Withdrawn</option>
                </select>
            </div>
            <div class="col-md-2">
                <select class="form-select" name="sort">
                    <option value="enrollmentDate" ${param.sort == 'enrollmentDate' ? 'selected' : ''}>Date</option>
                    <option value="courseCode"     ${param.sort == 'courseCode'     ? 'selected' : ''}>Course Code</option>
                    <option value="credits"        ${param.sort == 'credits'        ? 'selected' : ''}>Credits</option>
                </select>
            </div>
            <div class="col-md-2">
                <button type="submit" class="btn btn-primary w-100">Filter</button>
            </div>
        </form>

        <c:choose>
            <c:when test="${empty enrollments}">
                <div class="alert alert-info">
                    <i class="bi bi-info-circle"></i> You have no enrollment history yet.
                    <a href="${pageContext.request.contextPath}/student/enroll" class="alert-link">Browse available courses</a>.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle">
                        <caption class="visually-hidden">Your enrollment history</caption>
                        <thead class="table-dark">
                            <tr>
                                <th scope="col">Enrollment ID</th>
                                <th scope="col">Course</th>
                                <th scope="col">Title</th>
                                <th scope="col">Credits</th>
                                <th scope="col">Instructor</th>
                                <th scope="col">Acad. Year</th>
                                <th scope="col">Semester</th>
                                <th scope="col">Date</th>
                                <th scope="col">Status</th>
                                <th scope="col">Grade</th>
                                <th scope="col"></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${enrollments}" var="enr">
                                <tr>
                                    <td><span class="text-monospace"><c:out value="${enr.publicId}"/></span></td>
                                    <td><c:out value="${enr.courseCode}"/></td>
                                    <td><c:out value="${enr.courseTitle}"/></td>
                                    <td><c:out value="${enr.credits}"/></td>
                                    <td><c:out value="${enr.instructorName}" default="—"/></td>
                                    <td><c:out value="${enr.academicYear}" default="—"/></td>
                                    <td><c:out value="${enr.semester}" default="—"/></td>
                                    <td><c:out value="${enr.formattedEnrollmentDate}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${enr.status == 'ENROLLED'}"><span class="badge bg-success">Active</span></c:when>
                                            <c:when test="${enr.status == 'COMPLETED'}"><span class="badge bg-primary">Completed</span></c:when>
                                            <c:when test="${enr.status == 'DROPPED'}"><span class="badge bg-warning text-dark">Dropped</span></c:when>
                                            <c:when test="${enr.status == 'WITHDRAWN'}"><span class="badge bg-secondary">Withdrawn</span></c:when>
                                            <c:otherwise><span class="badge bg-light text-dark"><c:out value="${enr.status}"/></span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty enr.gradeLetter}">
                                                <c:out value="${enr.gradeLetter}"/>
                                                <c:if test="${not empty enr.gradePoint}">
                                                    <small class="text-muted">(${enr.gradePoint})</small>
                                                </c:if>
                                            </c:when>
                                            <c:otherwise><span class="text-muted">—</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <button type="button" class="btn btn-sm btn-outline-secondary details-btn"
                                                data-bs-toggle="modal" data-bs-target="#detailsModal"
                                                data-public-id="${fn:escapeXml(enr.publicId)}"
                                                data-course-code="${fn:escapeXml(enr.courseCode)}"
                                                data-course-title="${fn:escapeXml(enr.courseTitle)}"
                                                data-credits="${enr.credits}"
                                                data-instructor="${fn:escapeXml(enr.instructorName)}"
                                                data-academic-year="${fn:escapeXml(enr.academicYear)}"
                                                data-semester="${fn:escapeXml(enr.semester)}"
                                                data-enrollment-date="${fn:escapeXml(enr.formattedEnrollmentDate)}"
                                                data-status="${fn:escapeXml(enr.status)}"
                                                data-grade-letter="${fn:escapeXml(enr.gradeLetter)}"
                                                data-grade-point="${enr.gradePoint}">
                                            Details
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination (server-controlled) -->
                <c:if test="${totalPages > 1}">
                    <nav aria-label="Enrollment history pages">
                        <ul class="pagination justify-content-center">
                            <c:if test="${currentPage > 1}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage - 1}&search=${fn:escapeXml(param.search)}&status=${fn:escapeXml(param.status)}&sort=${fn:escapeXml(param.sort)}">«</a>
                                </li>
                            </c:if>
                            <c:forEach begin="1" end="${totalPages}" var="p">
                                <li class="page-item ${p == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="?page=${p}&search=${fn:escapeXml(param.search)}&status=${fn:escapeXml(param.status)}&sort=${fn:escapeXml(param.sort)}">${p}</a>
                                </li>
                            </c:forEach>
                            <c:if test="${currentPage < totalPages}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage + 1}&search=${fn:escapeXml(param.search)}&status=${fn:escapeXml(param.status)}&sort=${fn:escapeXml(param.sort)}">»</a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Detail Modal -->
    <div class="modal fade" id="detailsModal" tabindex="-1" aria-labelledby="detailsModalLabel" aria-hidden="true">
        <div class="modal-dialog">
            <div class="modal-content">
                <div class="modal-header">
                    <h5 class="modal-title" id="detailsModalLabel">Enrollment Details</h5>
                    <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                </div>
                <div class="modal-body">
                    <dl class="row">
                        <dt class="col-sm-5">Enrollment ID</dt>
                        <dd class="col-sm-7" id="detailPublicId"></dd>
                        <dt class="col-sm-5">Course</dt>
                        <dd class="col-sm-7" id="detailCourse"></dd>
                        <dt class="col-sm-5">Credits</dt>
                        <dd class="col-sm-7" id="detailCredits"></dd>
                        <dt class="col-sm-5">Instructor</dt>
                        <dd class="col-sm-7" id="detailInstructor"></dd>
                        <dt class="col-sm-5">Academic Year</dt>
                        <dd class="col-sm-7" id="detailAcademicYear"></dd>
                        <dt class="col-sm-5">Semester</dt>
                        <dd class="col-sm-7" id="detailSemester"></dd>
                        <dt class="col-sm-5">Enrollment Date</dt>
                        <dd class="col-sm-7" id="detailDate"></dd>
                        <dt class="col-sm-5">Status</dt>
                        <dd class="col-sm-7" id="detailStatus"></dd>
                        <dt class="col-sm-5">Grade</dt>
                        <dd class="col-sm-7" id="detailGrade"></dd>
                    </dl>
                </div>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
    <script>
        // Populate detail modal
        document.addEventListener('click', function(e) {
            if (e.target.classList.contains('details-btn')) {
                const btn = e.target;
                document.getElementById('detailPublicId').textContent = btn.dataset.publicId || '—';
                document.getElementById('detailCourse').textContent = (btn.dataset.courseCode || '') + ' – ' + (btn.dataset.courseTitle || '');
                document.getElementById('detailCredits').textContent = btn.dataset.credits || '—';
                document.getElementById('detailInstructor').textContent = btn.dataset.instructor || '—';
                document.getElementById('detailAcademicYear').textContent = btn.dataset.academicYear || '—';
                document.getElementById('detailSemester').textContent = btn.dataset.semester || '—';
                document.getElementById('detailDate').textContent = btn.dataset.enrollmentDate || '—';
                document.getElementById('detailStatus').textContent = btn.dataset.status || '—';
                document.getElementById('detailGrade').textContent = btn.dataset.gradeLetter
                    ? (btn.dataset.gradeLetter + (btn.dataset.gradePoint ? ' (' + btn.dataset.gradePoint + ')' : ''))
                    : '—';
            }
        });
    </script>
</body>
</html>