<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Official Transcript - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        @media print {
            .no-print { display: none !important; }
            .semester-table { break-inside: avoid; }
            body { background: #fff !important; }
            .table { font-size: 11pt; }
            footer { display: block; }
        }
        .transcript-header {
            border-bottom: 2px solid #333;
            padding-bottom: 1rem;
            margin-bottom: 2rem;
        }
        .seal {
            opacity: 0.5;
            font-size: 5rem;
            position: absolute;
            right: 20px;
            top: 20px;
            color: #ccc;
            pointer-events: none;
        }
    </style>
</head>
<body>
    <div class="container my-4" id="transcript-content">
        <!-- Official Header -->
        <div class="transcript-header row">
            <div class="col-md-8">
                <h2>University Student Management System</h2>
                <h3 class="text-muted">Academic Transcript</h3>
            </div>
            <div class="col-md-4 text-end position-relative">
                <span class="seal"><i class="bi bi-shield-check"></i></span>
                <p class="fw-bold mb-0">Transcript #: <c:out value="${transcriptId}" default="—"/></p>
                <p class="mb-0"><small class="text-muted">Generated: <c:out value="${generatedDate}" default="—"/></small></p>
                <p class="mb-0"><small class="text-muted">Valid until: <c:out value="${validUntil}" default="—"/></small></p>
            </div>
        </div>

        <!-- Student Information -->
        <div class="row mb-4">
            <div class="col-sm-6">
                <table class="table table-sm table-borderless">
                    <tr><th class="text-muted" width="150">Student Name:</th><td><c:out value="${studentFullName}" default="—"/></td></tr>
                    <tr><th class="text-muted">Student ID:</th><td><c:out value="${studentId}" default="—"/></td></tr>
                    <tr><th class="text-muted">Program:</th><td><c:out value="${studentProgram}" default="—"/></td></tr>
                    <tr><th class="text-muted">Department:</th><td><c:out value="${studentDepartment}" default="—"/></td></tr>
                </table>
            </div>
            <div class="col-sm-6">
                <table class="table table-sm table-borderless">
                    <tr><th class="text-muted" width="150">Admission Year:</th><td><c:out value="${admissionYear}" default="—"/></td></tr>
                    <tr><th class="text-muted">Current Level:</th><td><c:out value="${studyLevel}" default="—"/></td></tr>
                    <tr><th class="text-muted">Academic Standing:</th><td><c:out value="${academicStanding}" default="—"/></td></tr>
                    <tr><th class="text-muted">Cumulative GPA:</th><td><strong><c:out value="${cumulativeGpa}" default="—"/></strong></td></tr>
                </table>
            </div>
        </div>

        <!-- Semester Records -->
        <c:choose>
            <c:when test="${empty semesters}">
                <div class="alert alert-info">No records available.</div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${semesters}" var="semester">
                    <h5 class="mt-4"><c:out value="${semester.academicYear}"/> – <c:out value="${semester.name}"/></h5>
                    <div class="table-responsive">
                        <table class="table table-bordered table-hover mb-4 semester-table">
                            <caption class="visually-hidden">
                                Transcript for <c:out value="${studentFullName}"/>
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
                                        <td class="text-center"><c:out value="${course.credits}"/></td>
                                        <td class="text-center">
                                            <c:out value="${course.gradeLetter}" default="—"/>
                                        </td>
                                        <td class="text-center">
                                            <c:out value="${course.gradePoint}" default="—"/>
                                        </td>
                                        <td class="text-center">
                                            <c:choose>
                                                <c:when test="${empty course.status || course.status eq 'PENDING'}">
                                                    <span class="badge bg-secondary">Pending</span>
                                                </c:when>
                                                <c:when test="${course.status eq 'FAILED'}">
                                                    <span class="badge bg-danger">Failed</span>
                                                </c:when>
                                                <c:when test="${course.status eq 'INCOMPLETE'}">
                                                    <span class="badge bg-warning text-dark">Incomplete</span>
                                                </c:when>
                                                <c:when test="${course.status eq 'WITHDRAWN'}">
                                                    <span class="badge bg-dark">Withdrawn</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-success">Passed</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                                <tr class="table-active fw-bold">
                                    <td colspan="2">Semester Summary</td>
                                    <td class="text-center"><c:out value="${semester.totalCredits}" default="0"/></td>
                                    <td colspan="2" class="text-end">
                                        GPA: <c:out value="${semester.gpa}" default="—"/>
                                    </td>
                                    <td class="text-center">
                                        Earned: <c:out value="${semester.creditsEarned}" default="0"/>
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </c:forEach>

                <!-- Cumulative Summary -->
                <div class="row mt-4">
                    <div class="col-md-8">
                        <p class="fw-bold">Total Credits Attempted: <c:out value="${totalCredits}"/> | Credits Earned: <c:out value="${completedCredits}"/></p>
                    </div>
                    <div class="col-md-4 text-end">
                        <p class="fw-bold">Cumulative GPA: <c:out value="${cumulativeGpa}"/></p>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>

        <!-- Verification Footer -->
        <div class="mt-5 text-muted small border-top pt-3">
            <p>This is an official transcript issued by University Student Management System. It contains the complete academic record as of the date issued. Any alterations or erasures make this transcript invalid.</p>
            <p>Verification Code: <c:out value="${verificationCode}" default="—"/></p>
        </div>
    </div>

    <!-- Action Buttons (hidden when printing) -->
    <div class="container text-center mb-4 no-print">
        <button class="btn btn-outline-secondary me-2" onclick="window.print()">
            <i class="bi bi-printer"></i> Print Transcript
        </button>
        <a href="${pageContext.request.contextPath}/grade/download-transcript" class="btn btn-primary">
            <i class="bi bi-download"></i> Download PDF
        </a>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
</body>
</html>