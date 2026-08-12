<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Grade Distribution - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 900px; margin: 30px auto; }
        .stat-box { text-align: center; padding: 20px; border-radius: 8px; }
        @media print {
            .no-print { display: none !important; }
            footer { display: none !important; }
            body { background: #fff !important; }
            .card { box-shadow: none !important; border: none !important; }
            table { page-break-inside: auto; }
            tr { page-break-inside: avoid; }
        }
    </style>
</head>
<body>
    <!-- Navigation Bar (hidden when printing) -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark no-print">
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
            <div class="card-header bg-info text-white">
                <h4 class="mb-0"><i class="bi bi-bar-chart-fill" aria-hidden="true"></i> Grade Distribution</h4>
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

                <!-- Step 1: Select Course Offering -->
                <c:if test="${empty selectedOffering}">
                    <c:choose>
                        <c:when test="${empty offerings}">
                            <div class="alert alert-info" role="status" aria-live="polite">
                                <i class="bi bi-info-circle" aria-hidden="true"></i>
                                No course offerings are available.
                            </div>
                        </c:when>
                        <c:otherwise>
                            <form action="${pageContext.request.contextPath}/report/grade-distribution" method="get" class="mb-4">
                                <div class="mb-3">
                                    <label for="offeringId" class="form-label">Select Course Offering</label>
                                    <select class="form-select" id="offeringId" name="offeringId" required>
                                        <option value="">-- Choose offering --</option>
                                        <c:forEach items="${offerings}" var="off">
                                            <option value="${off.id}" ${param.offeringId == off.id ? 'selected' : ''}>
                                                <c:out value="${off.courseCode} - ${off.courseTitle} (${off.semesterName})"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary">
                                    <i class="bi bi-arrow-right" aria-hidden="true"></i> Load Distribution
                                </button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </c:if>

                <!-- Step 2: Grade Distribution Display -->
                <c:if test="${not empty selectedOffering}">
                    <h5 class="mb-3">
                        <c:out value="${selectedOffering.courseCode}"/> - 
                        <c:out value="${selectedOffering.courseTitle}"/>
                        <small class="text-muted"> (<c:out value="${selectedOffering.semesterName}"/>)</small>
                    </h5>

                    <c:if test="${not empty gradeDistribution}">
                        <!-- Summary cards -->
                        <div class="row g-3 mb-4">
                            <div class="col-md-4">
                                <div class="stat-box bg-light border">
                                    <h6>Total Students</h6>
                                    <h2 class="mb-0"><c:out value="${gradeDistribution.totalStudents}"/></h2>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="stat-box bg-light border">
                                    <h6>Average GPA</h6>
                                    <h2 class="mb-0"><c:out value="${gradeDistribution.averageGpa}"/></h2>
                                </div>
                            </div>
                            <div class="col-md-4">
                                <div class="stat-box bg-light border">
                                    <h6>Pass Rate</h6>
                                    <h2 class="mb-0"><c:out value="${gradeDistribution.passRate}"/>%</h2>
                                </div>
                            </div>
                        </div>

                        <!-- Grade Breakdown Table -->
                        <h6 class="mb-2">Grade Breakdown</h6>
                        <div class="table-responsive">
                            <table class="table table-bordered table-hover align-middle">
                                <caption class="visually-hidden">Grade distribution for <c:out value="${selectedOffering.courseCode}"/></caption>
                                <thead class="table-dark">
                                    <tr>
                                        <th scope="col">Grade</th>
                                        <th scope="col" class="text-center">Count</th>
                                        <th scope="col" class="text-center">Percentage</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${gradeDistribution.gradeCounts}" var="entry">
                                        <tr>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${entry.grade eq 'A+' or entry.grade eq 'A' or entry.grade eq 'A-'}">
                                                        <span class="badge bg-success"><c:out value="${entry.grade}"/></span>
                                                    </c:when>
                                                    <c:when test="${entry.grade eq 'B+' or entry.grade eq 'B' or entry.grade eq 'B-'}">
                                                        <span class="badge bg-primary"><c:out value="${entry.grade}"/></span>
                                                    </c:when>
                                                    <c:when test="${entry.grade eq 'C+' or entry.grade eq 'C' or entry.grade eq 'C-'}">
                                                        <span class="badge bg-warning text-dark"><c:out value="${entry.grade}"/></span>
                                                    </c:when>
                                                    <c:when test="${entry.grade eq 'D+' or entry.grade eq 'D'}">
                                                        <span class="badge bg-danger"><c:out value="${entry.grade}"/></span>
                                                    </c:when>
                                                    <c:when test="${entry.grade eq 'F'}">
                                                        <span class="badge bg-dark"><c:out value="${entry.grade}"/></span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-secondary"><c:out value="${entry.grade}"/></span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-center"><c:out value="${entry.count}"/></td>
                                            <td class="text-center"><c:out value="${entry.percentage}"/>%</td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <div class="d-flex justify-content-end no-print mt-3">
                            <!-- Print button handled by external JS -->
                            <button type="button" class="btn btn-outline-secondary me-2" id="printBtn">
                                <i class="bi bi-printer" aria-hidden="true"></i> Print
                            </button>
                            <a href="${pageContext.request.contextPath}/report/grade-distribution" class="btn btn-outline-primary">
                                <i class="bi bi-arrow-left" aria-hidden="true"></i> Back
                            </a>
                        </div>
                    </c:if>
                    <c:if test="${empty gradeDistribution}">
                        <div class="alert alert-info" role="status" aria-live="polite">
                            <i class="bi bi-info-circle" aria-hidden="true"></i> No grades available for this offering.
                        </div>
                        <a href="${pageContext.request.contextPath}/report/grade-distribution" class="btn btn-outline-primary no-print">
                            <i class="bi bi-arrow-left" aria-hidden="true"></i> Back
                        </a>
                    </c:if>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Footer (hidden when printing) -->
    <footer class="bg-dark text-white text-center py-3 mt-5 no-print">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- External script for print functionality (no inline JS) -->
    <script src="${pageContext.request.contextPath}/js/report.js" defer></script>
</body>
</html>