<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Report - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 1000px; margin: 30px auto; }
        .summary-box { text-align: center; padding: 20px; border-radius: 8px; background: #f8f9fa; border: 1px solid #dee2e6; }
        @media print {
            .no-print { display: none !important; }
            footer { display: none !important; }
            body { background: #fff !important; }
            .card { box-shadow: none !important; border: none !important; }
            table { page-break-inside: auto; }
            tr { page-break-inside: avoid; }
            .container { max-width: 100% !important; }
        }
    </style>
</head>
<body>
    <!-- Navigation Bar (hidden when printing) -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark no-print">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-mortarboard-fill" aria-hidden="true"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin/students">
                            <i class="bi bi-people" aria-hidden="true"></i> Students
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
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0"><i class="bi bi-file-earmark-person" aria-hidden="true"></i> Student Report</h4>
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

                <!-- Step 1: Select Student -->
                <c:if test="${empty selectedStudent}">
                    <form action="${pageContext.request.contextPath}/admin/student-report" method="get" class="mb-4">
                        <div class="mb-3">
                            <label for="studentId" class="form-label">Select Student</label>
                            <select class="form-select" id="studentId" name="studentId" required>
                                <option value="">-- Choose student --</option>
                                <c:forEach items="${students}" var="s">
                                    <option value="${s.id}" ${param.studentId == s.id ? 'selected' : ''}>
                                        <c:out value="${s.fullName}"/> (<c:out value="${s.registrationNumber}"/>)
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-arrow-right" aria-hidden="true"></i> Load Report
                        </button>
                    </form>
                </c:if>

                <!-- Step 2: Report Display -->
                <c:if test="${not empty selectedStudent}">
                    <!-- Report Header (visible in print) -->
                    <div class="row mb-4">
                        <div class="col-md-6">
                            <h5><c:out value="${selectedStudent.fullName}"/></h5>
                            <small class="text-muted">Registration #: <c:out value="${selectedStudent.registrationNumber}"/></small><br>
                            <small class="text-muted">Program: <c:out value="${selectedStudent.program}"/></small><br>
                            <small class="text-muted">Status: 
                                <c:choose>
                                    <c:when test="${selectedStudent.status eq 'ACTIVE'}">
                                        <span class="badge bg-success">Active</span>
                                    </c:when>
                                    <c:when test="${selectedStudent.status eq 'INACTIVE'}">
                                        <span class="badge bg-secondary">Inactive</span>
                                    </c:when>
                                    <c:when test="${selectedStudent.status eq 'GRADUATED'}">
                                        <span class="badge bg-primary">Graduated</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-secondary">Unknown</span>
                                    </c:otherwise>
                                </c:choose>
                            </small>
                        </div>
                        <div class="col-md-6 text-md-end">
                            <div class="row g-2">
                                <div class="col-6">
                                    <div class="summary-box">
                                        <h6>Cumulative GPA</h6>
                                        <h3 class="mb-0"><c:out value="${cumulativeGpa}" default="—"/></h3>
                                    </div>
                                </div>
                                <div class="col-6">
                                    <div class="summary-box">
                                        <h6>Completed Credits</h6>
                                        <h3 class="mb-0"><c:out value="${completedCredits}" default="0"/></h3>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Enrollment History -->
                    <h6 class="mb-2">Enrollment History</h6>
                    <c:if test="${not empty enrollmentHistory}">
                        <div class="table-responsive">
                            <table class="table table-bordered table-hover align-middle">
                                <caption class="visually-hidden">
                                    Enrollment history for <c:out value="${selectedStudent.fullName}"/>
                                </caption>
                                <thead class="table-dark">
                                    <tr>
                                        <th scope="col">Course</th>
                                        <th scope="col">Title</th>
                                        <th scope="col" class="text-center">Credits</th>
                                        <th scope="col" class="text-center">Status</th>
                                        <th scope="col" class="text-center">Grade</th>
                                        <th scope="col">Semester</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${enrollmentHistory}" var="enr">
                                        <tr>
                                            <th scope="row"><c:out value="${enr.courseCode}"/></th>
                                            <td><c:out value="${enr.courseTitle}"/></td>
                                            <td class="text-center"><c:out value="${enr.credits}"/></td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${enr.status eq 'ENROLLED'}"><span class="badge bg-success">Active</span></c:when>
                                                    <c:when test="${enr.status eq 'COMPLETED'}"><span class="badge bg-primary">Completed</span></c:when>
                                                    <c:when test="${enr.status eq 'DROPPED'}"><span class="badge bg-warning text-dark">Dropped</span></c:when>
                                                    <c:when test="${enr.status eq 'WITHDRAWN'}"><span class="badge bg-secondary">Withdrawn</span></c:when>
                                                    <c:otherwise><span class="badge bg-light text-dark"><c:out value="${enr.status}"/></span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center">
                                                <c:out value="${enr.gradeLetter}" default="—"/>
                                                <c:if test="${not empty enr.gradePoint}">
                                                    <small class="text-muted">(<c:out value="${enr.gradePoint}"/>)</small>
                                                </c:if>
                                            </td>
                                            <td><c:out value="${enr.semester}"/></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <!-- Windowed Pagination -->
                        <c:if test="${totalPages > 1}">
                            <c:set var="startPage" value="${currentPage - 2}"/>
                            <c:set var="endPage" value="${currentPage + 2}"/>
                            <c:if test="${startPage < 1}"><c:set var="startPage" value="1"/><c:set var="endPage" value="${startPage + 4}"/></c:if>
                            <c:if test="${endPage > totalPages}"><c:set var="endPage" value="${totalPages}"/><c:set var="startPage" value="${endPage - 4}"/><c:if test="${startPage < 1}"><c:set var="startPage" value="1"/></c:if></c:if>

                            <nav aria-label="Enrollment history pagination">
                                <ul class="pagination justify-content-center">
                                    <c:if test="${currentPage > 1}">
                                        <li class="page-item">
                                            <c:url var="prevUrl" value="/admin/student-report">
                                                <c:param name="studentId" value="${selectedStudent.id}"/>
                                                <c:param name="page" value="${currentPage - 1}"/>
                                            </c:url>
                                            <a class="page-link" href="${prevUrl}" aria-label="Previous">«</a>
                                        </li>
                                    </c:if>

                                    <c:if test="${startPage > 1}">
                                        <c:url var="firstUrl" value="/admin/student-report">
                                            <c:param name="studentId" value="${selectedStudent.id}"/>
                                            <c:param name="page" value="1"/>
                                        </c:url>
                                        <li class="page-item"><a class="page-link" href="${firstUrl}">1</a></li>
                                        <c:if test="${startPage > 2}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                                    </c:if>

                                    <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                        <c:url var="pageUrl" value="/admin/student-report">
                                            <c:param name="studentId" value="${selectedStudent.id}"/>
                                            <c:param name="page" value="${i}"/>
                                        </c:url>
                                        <li class="page-item ${i == currentPage ? 'active' : ''}">
                                            <a class="page-link" href="${pageUrl}" <c:if test="${i == currentPage}">aria-current="page"</c:if>>
                                                <c:out value="${i}"/>
                                            </a>
                                        </li>
                                    </c:forEach>

                                    <c:if test="${endPage < totalPages}">
                                        <c:if test="${endPage < totalPages - 1}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                                        <c:url var="lastUrl" value="/admin/student-report">
                                            <c:param name="studentId" value="${selectedStudent.id}"/>
                                            <c:param name="page" value="${totalPages}"/>
                                        </c:url>
                                        <li class="page-item"><a class="page-link" href="${lastUrl}"><c:out value="${totalPages}"/></a></li>
                                    </c:if>

                                    <c:if test="${currentPage < totalPages}">
                                        <c:url var="nextUrl" value="/admin/student-report">
                                            <c:param name="studentId" value="${selectedStudent.id}"/>
                                            <c:param name="page" value="${currentPage + 1}"/>
                                        </c:url>
                                        <li class="page-item">
                                            <a class="page-link" href="${nextUrl}" aria-label="Next">»</a>
                                        </li>
                                    </c:if>
                                </ul>
                            </nav>
                        </c:if>
                    </c:if>
                    <c:if test="${empty enrollmentHistory}">
                        <div class="alert alert-info" role="status">
                            <i class="bi bi-info-circle" aria-hidden="true"></i>
                            No enrollment records were found for this student.
                        </div>
                    </c:if>

                    <!-- Print & Back Buttons -->
                    <div class="d-flex justify-content-end no-print mt-3">
                        <button type="button" class="btn btn-outline-secondary me-2" id="printBtn">
                            <i class="bi bi-printer" aria-hidden="true"></i> Print
                        </button>
                        <a href="${pageContext.request.contextPath}/admin/student-report" class="btn btn-outline-primary">
                            <i class="bi bi-arrow-left" aria-hidden="true"></i> Back
                        </a>
                    </div>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Footer (hidden when printing) -->
    <footer class="bg-dark text-white text-center py-3 mt-5 no-print">
        <p class="mb-0">&copy; ${currentYear} University Student Management System. All rights reserved.</p>
    </footer>

    <!-- External JS for print functionality (no inline script) -->
    <script src="${pageContext.request.contextPath}/js/report.js" defer></script>
</body>
</html>