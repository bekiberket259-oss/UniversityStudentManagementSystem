<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student List - University Student Management</title>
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
            <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-mortarboard-fill" aria-hidden="true"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">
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

    <!-- Main Content -->
    <div class="container mt-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2 class="mb-0"><i class="bi bi-people" aria-hidden="true"></i> Students</h2>
            <a href="${pageContext.request.contextPath}/admin/students/add" class="btn btn-primary">
                <i class="bi bi-plus-circle" aria-hidden="true"></i> Add New Student
            </a>
        </div>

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

        <!-- Search & Filter Bar -->
        <form class="row g-2 mb-3" method="get" action="${pageContext.request.contextPath}/admin/students">
            <div class="col-md-4">
                <input type="text" class="form-control" name="search" maxlength="100"
                       placeholder="Search by name, reg number, or email"
                       value="<c:out value='${param.search}'/>">
            </div>
            <div class="col-md-2">
                <select class="form-select" name="status">
                    <option value="">All Statuses</option>
                    <option value="ACTIVE" ${param.status == 'ACTIVE' ? 'selected' : ''}>Active</option>
                    <option value="INACTIVE" ${param.status == 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                    <option value="GRADUATED" ${param.status == 'GRADUATED' ? 'selected' : ''}>Graduated</option>
                    <option value="SUSPENDED" ${param.status == 'SUSPENDED' ? 'selected' : ''}>Suspended</option>
                </select>
            </div>
            <div class="col-md-2">
                <button type="submit" class="btn btn-outline-primary w-100">
                    <i class="bi bi-search" aria-hidden="true"></i> Search
                </button>
            </div>
            <div class="col-md-2">
                <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-outline-secondary w-100">
                    <i class="bi bi-arrow-counterclockwise" aria-hidden="true"></i> Reset
                </a>
            </div>
        </form>

        <!-- Result count (if available) -->
        <c:if test="${not empty totalStudents}">
            <p class="text-muted small">
                Showing <strong><c:out value="${firstResult}"/>–<c:out value="${lastResult}"/></strong>
                of <strong><c:out value="${totalStudents}"/></strong> students
            </p>
        </c:if>

        <!-- Students Table -->
        <c:choose>
            <c:when test="${empty students}">
                <c:choose>
                    <c:when test="${not empty param.search or not empty param.status}">
                        <div class="alert alert-info">
                            <i class="bi bi-search" aria-hidden="true"></i>
                            No students match your search/filter.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-info">
                            <i class="bi bi-info-circle" aria-hidden="true"></i>
                            No students have been registered yet.
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle">
                        <caption class="visually-hidden">Student list</caption>
                        <thead class="table-dark">
                            <tr>
                                <th scope="col">Reg. Number</th>
                                <th scope="col">Full Name</th>
                                <th scope="col">Department</th>
                                <th scope="col">Campus</th>
                                <th scope="col">Program</th>
                                <th scope="col">Year</th>
                                <th scope="col">Status</th>
                                <th scope="col" class="text-center">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${students}" var="student">
                                <tr>
                                    <td><c:out value="${student.registrationNumber}"/></td>
                                    <td><c:out value="${student.fullName}"/></td>
                                    <td><c:out value="${student.departmentName}" default="—"/></td>
                                    <td><c:out value="${student.campusName}" default="—"/></td>
                                    <td><c:out value="${student.program}"/></td>
                                    <td><c:out value="${student.year}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${student.status eq 'ACTIVE'}">
                                                <span class="badge bg-success">Active</span>
                                            </c:when>
                                            <c:when test="${student.status eq 'INACTIVE'}">
                                                <span class="badge bg-secondary">Inactive</span>
                                            </c:when>
                                            <c:when test="${student.status eq 'GRADUATED'}">
                                                <span class="badge bg-primary">Graduated</span>
                                            </c:when>
                                            <c:when test="${student.status eq 'SUSPENDED'}">
                                                <span class="badge bg-warning text-dark">Suspended</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-light text-dark"><c:out value="${student.status}"/></span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-center">
                                        <!-- View -->
                                        <a href="${pageContext.request.contextPath}/admin/students/view?id=${student.id}"
                                           class="btn btn-sm btn-outline-primary"
                                           aria-label="View student ${fn:escapeXml(student.fullName)}">
                                            <i class="bi bi-eye" aria-hidden="true"></i>
                                        </a>
                                        <!-- Edit -->
                                        <a href="${pageContext.request.contextPath}/admin/students/edit?id=${student.id}"
                                           class="btn btn-sm btn-outline-warning"
                                           aria-label="Edit student ${fn:escapeXml(student.fullName)}">
                                            <i class="bi bi-pencil" aria-hidden="true"></i>
                                        </a>
                                        <!-- Delete (POST with CSRF, event listener confirmation) -->
                                        <form action="${pageContext.request.contextPath}/admin/students/delete" method="post"
                                              class="d-inline delete-form">
                                            <input type="hidden" name="id" value="${student.id}">
                                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger"
                                                    aria-label="Delete student ${fn:escapeXml(student.fullName)}">
                                                <i class="bi bi-trash" aria-hidden="true"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination (windowed) -->
                <c:if test="${totalPages > 1}">
                    <c:set var="querySuffix" value="&search=${fn:escapeXml(param.search)}&status=${fn:escapeXml(param.status)}"/>
                    <nav aria-label="Student list pagination">
                        <ul class="pagination justify-content-center">
                            <c:if test="${currentPage > 1}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage - 1}${querySuffix}" aria-label="Previous">«</a>
                                </li>
                            </c:if>

                            <c:set var="startPage" value="${currentPage - 2}"/>
                            <c:set var="endPage" value="${currentPage + 2}"/>
                            <c:if test="${startPage < 1}"><c:set var="startPage" value="1"/><c:set var="endPage" value="${startPage + 4}"/></c:if>
                            <c:if test="${endPage > totalPages}"><c:set var="endPage" value="${totalPages}"/><c:set var="startPage" value="${endPage - 4}"/><c:if test="${startPage < 1}"><c:set var="startPage" value="1"/></c:if></c:if>

                            <c:if test="${startPage > 1}">
                                <li class="page-item"><a class="page-link" href="?page=1${querySuffix}">1</a></li>
                                <c:if test="${startPage > 2}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                            </c:if>

                            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="?page=${i}${querySuffix}" <c:if test="${i == currentPage}">aria-current="page"</c:if>>${i}</a>
                                </li>
                            </c:forEach>

                            <c:if test="${endPage < totalPages}">
                                <c:if test="${endPage < totalPages - 1}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                                <li class="page-item"><a class="page-link" href="?page=${totalPages}${querySuffix}">${totalPages}</a></li>
                            </c:if>

                            <c:if test="${currentPage < totalPages}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage + 1}${querySuffix}" aria-label="Next">»</a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <script>
        // Centralised delete confirmation – no inline onclick
        document.querySelectorAll('.delete-form').forEach(function (form) {
            form.addEventListener('submit', function (event) {
                if (!confirm('Are you sure you want to delete this student?')) {
                    event.preventDefault();
                }
            });
        });
    </script>
</body>
</html>