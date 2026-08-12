<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Grade Report - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .gpa-display { font-size: 1.5rem; font-weight: bold; }
        .semester-card { margin-bottom: 1.5rem; }
        @media print {
            .no-print { display: none !important; }
            .semester-card { break-inside: avoid; }
            footer { display: none !important; }
            body { background: #fff !important; }
        }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark no-print">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/dashboard">
                            <i class="bi bi-speedometer2"></i> Dashboard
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
        <!-- Student Information -->
        <div class="row mb-3">
            <div class="col-md-8">
                <h2 class="mb-0"><i class="bi bi-card-checklist"></i> Grade Report</h2>
                <p class="lead">
                    <c:out value="${studentFullName}" default="Student"/><br>
                    <small class="text-muted">
                        Student ID: <c:out value="${studentId}" default="—"/>
                        <c:if test="${not empty studentProgram}"> | Program: <c:out value="${studentProgram}"/></c:if>
                    </small>
                </p>
            </div>
            <div class="col-md-4 text-end no-print">
                <button type="button" class="btn btn-outline-secondary me-2" onclick="window.print()">
                    <i class="bi bi-printer"></i> Print
                </button>
                <a href="${pageContext.request.contextPath}/grade/download-transcript" class="btn btn-primary">
                    <i class="bi bi-download"></i> Download Transcript
                </a>
            </div>
        </div>

        <!-- Summary Cards -->
        <div class="row g-3 mb-4">
            <div class="col-md-3">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <small class="text-muted">Cumulative GPA</small>
                        <h2 class="fw-bold mb-0"><c:out value="${cumulativeGpa}" default="—"/></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <small class="text-muted">Total Credits</small>
                        <h2 class="fw-bold mb-0"><c:out value="${totalCredits}" default="0"/></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <small class="text-muted">Completed Credits</small>
                        <h2 class="fw-bold mb-0"><c:out value="${completedCredits}" default="0"/></h2>
                    </div>
                </div>
            </div>
            <div class="col-md-3">
                <div class="card h-100 text-center">
                    <div class="card-body">
                        <small class="text-muted">Academic Standing</small>
                        <h5 class="mt-2 mb-0"><c:out value="${academicStanding}" default="—"/></h5>
                    </div>
                </div>
            </div>
        </div>

        <!-- Semester Breakdown -->
        <c:choose>
            <c:when test="${empty semesters}">
                <div class="alert alert-info">
                    <i class="bi bi-info-circle"></i> No published grades available.
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${semesters}" var="semester">
                    <div class="card semester-card">
                        <div class="card-header d-flex justify-content-between align-items-center">
                            <h5 class="mb-0">
                                <c:out value="${semester.academicYear}"/> — <c:out value="${semester.name}"/>
                            </h5>
                            <div class="d-flex gap-2">
                                <span class="badge bg-primary fs-6">
                                    GPA: <c:out value="${semester.gpa}" default="—"/>
                                </span>
                                <span class="badge bg-secondary fs-6">
                                    Credits: <c:out value="${semester.totalCredits}" default="0"/>
                                </span>
                            </div>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-bordered table-hover mb-0">
                                    <caption class="visually-hidden">
                                        Grade report for <c:out value="${studentFullName}"/>
                                    </caption>
                                    <thead class="table-light">
                                        <tr>
                                            <th scope="col">Course Code</th>
                                            <th scope="col">Course Title</th>
                                            <th scope="col">Credits</th>
                                            <th scope="col">Grade</th>
                                            <th scope="col">Grade Point</th>
                                            <th scope="col">Status</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${semester.courses}" var="course">
                                            <tr>
                                                <td><c:out value="${course.courseCode}"/></td>
                                                <td><c:out value="${course.courseTitle}"/></td>
                                                <td><c:out value="${course.credits}"/></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${course.gradeLetter eq 'A+' or course.gradeLetter eq 'A' or course.gradeLetter eq 'A-'}">
                                                            <span class="badge bg-success">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${course.gradeLetter eq 'B+' or course.gradeLetter eq 'B' or course.gradeLetter eq 'B-'}">
                                                            <span class="badge bg-primary">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${course.gradeLetter eq 'C+' or course.gradeLetter eq 'C' or course.gradeLetter eq 'C-'}">
                                                            <span class="badge bg-warning text-dark">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${course.gradeLetter eq 'D+' or course.gradeLetter eq 'D'}">
                                                            <span class="badge bg-warning text-dark">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:when>
                                                        <c:when test="${course.gradeLetter eq 'F'}">
                                                            <span class="badge bg-danger">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge bg-secondary">
                                                                <c:out value="${course.gradeLetter}" default="—"/>
                                                            </span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td><c:out value="${course.gradePoint}" default="—"/></td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${course.gradeLetter eq 'F'}">
                                                            <span class="badge bg-danger">Failed</span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span class="badge bg-success">Passed</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5 no-print">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
</body>
</html>