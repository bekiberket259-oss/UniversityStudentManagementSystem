<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Attendance Summary - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 900px; margin: 30px auto; }
        .table-hover tbody tr:hover { background-color: #f8f9fa; }
        @media print {
            .no-print { display: none !important; }
            footer { display: none !important; }
            body { background: #fff !important; }
            .table { font-size: 11pt; }
            .card-header { background-color: #f8f9fa !important; color: #000 !important; }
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
                <h4 class="mb-0"><i class="bi bi-clipboard-check" aria-hidden="true"></i> Attendance Summary</h4>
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
                    <form action="${pageContext.request.contextPath}/report/attendance-summary" method="get" class="mb-4">
                        <div class="mb-3">
                            <label for="offeringId" class="form-label">Select Course Offering</label>
                            <select class="form-select" id="offeringId" name="offeringId" required>
                                <option value="">-- Choose offering --</option>
                                <c:forEach items="${offerings}" var="off">
                                    <option value="${off.id}" ${param.offeringId == off.id ? 'selected' : ''}>
                                        <c:out value="${off.courseCode} - ${off.courseTitle} (${off.semester})"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-arrow-right" aria-hidden="true"></i> Load Attendance
                        </button>
                    </form>
                </c:if>

                <!-- Step 2: Attendance Summary Table -->
                <c:if test="${not empty selectedOffering}">
                    <h5 class="mb-3">
                        <c:out value="${selectedOffering.courseCode}"/> - 
                        <c:out value="${selectedOffering.courseTitle}"/>
                        <small class="text-muted"> (<c:out value="${selectedOffering.semester}"/>)</small>
                    </h5>

                    <c:if test="${not empty attendanceSummary}">
                        <div class="table-responsive">
                            <table class="table table-bordered table-hover align-middle">
                                <caption class="visually-hidden">Attendance summary per student</caption>
                                <thead class="table-dark">
                                    <tr>
                                        <th scope="col">Student ID</th>
                                        <th scope="col">Full Name</th>
                                        <th scope="col" class="text-center">Total Sessions</th>
                                        <th scope="col" class="text-center">Present</th>
                                        <th scope="col" class="text-center">Absent</th>
                                        <th scope="col" class="text-center">Late</th>
                                        <th scope="col" class="text-center">Excused</th>
                                        <th scope="col" class="text-center">Percentage</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${attendanceSummary}" var="record">
                                        <tr>
                                            <td scope="row"><c:out value="${record.registrationNumber}"/></td>
                                            <td><c:out value="${record.fullName}"/></td>
                                            <td class="text-center"><c:out value="${record.totalSessions}"/></td>
                                            <td class="text-center"><c:out value="${record.presentCount}"/></td>
                                            <td class="text-center"><c:out value="${record.absentCount}"/></td>
                                            <td class="text-center"><c:out value="${record.lateCount}"/></td>
                                            <td class="text-center"><c:out value="${record.excusedCount}"/></td>
                                            <td class="text-center">
                                                <c:choose>
                                                    <c:when test="${record.attendanceStatus eq 'GOOD'}">
                                                        <span class="badge bg-success"><c:out value="${record.attendancePercentage}"/>%</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-danger"><c:out value="${record.attendancePercentage}"/>%</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                        <div class="d-flex justify-content-end no-print">
                            <button type="button" class="btn btn-outline-secondary me-2" id="printBtn">
                                <i class="bi bi-printer" aria-hidden="true"></i> Print
                            </button>
                            <a href="${pageContext.request.contextPath}/report/attendance-summary" class="btn btn-outline-primary">
                                <i class="bi bi-arrow-left" aria-hidden="true"></i> Back
                            </a>
                        </div>
                    </c:if>
                    <c:if test="${empty attendanceSummary}">
                        <div class="alert alert-info" role="status" aria-live="polite">
                            <i class="bi bi-info-circle" aria-hidden="true"></i> No attendance records found for this offering.
                        </div>
                    </c:if>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Footer (hidden when printing) -->
    <footer class="bg-dark text-white text-center py-3 mt-5 no-print">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (remove if loaded globally) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Event listener for print button (no inline onclick) -->
    <script>
        document.getElementById('printBtn')?.addEventListener('click', function() {
            window.print();
        });
    </script>
</body>
</html>