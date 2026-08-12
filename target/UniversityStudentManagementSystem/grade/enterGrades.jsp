<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enter Grades - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 1000px; margin: 30px auto; }
        .grade-input { width: 90px; }
        .search-box { max-width: 250px; }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/instructor/dashboard">
                <i class="bi bi-mortarboard-fill"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/instructor/dashboard">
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

    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-info text-white">
                <h4 class="mb-0"><i class="bi bi-pencil-square"></i> Enter Grades</h4>
            </div>
            <div class="card-body">
                <!-- Flash Messages -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success" role="alert" aria-live="polite">
                        <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                    </div>
                </c:if>
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger" role="alert" aria-live="polite">
                        <i class="bi bi-exclamation-triangle"></i> <c:out value="${errorMessage}"/>
                    </div>
                </c:if>

                <!-- Step 1: Select Course Offering -->
                <c:if test="${empty selectedOffering}">
                    <form action="${pageContext.request.contextPath}/instructor/grades" method="get" class="mb-4">
                        <div class="mb-3">
                            <label for="offeringId" class="form-label">Select Course Offering</label>
                            <select class="form-select" id="offeringId" name="offeringId" required>
                                <option value="">-- Choose offering --</option>
                                <c:forEach items="${offerings}" var="off">
                                    <option value="${off.id}" ${param.offeringId eq off.id ? 'selected' : ''}>
                                        <c:out value="${off.courseCode} - ${off.courseTitle} (${off.semester})"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary">
                            <i class="bi bi-arrow-right"></i> Load Students
                        </button>
                    </form>
                </c:if>

                <!-- Step 2: Grade Entry Form -->
                <c:if test="${not empty selectedOffering}">
                    <h5 class="mb-3">
                        <c:out value="${selectedOffering.courseCode}"/> - 
                        <c:out value="${selectedOffering.courseTitle}"/>
                        <small class="text-muted"> (<c:out value="${selectedOffering.semester}"/>)</small>
                    </h5>

                    <c:if test="${not empty enrollments}">
                        <!-- Search -->
                        <div class="mb-3 search-box">
                            <input type="text" id="studentSearch" class="form-control" placeholder="Search student...">
                        </div>

                        <form id="gradeForm" action="${pageContext.request.contextPath}/instructor/grades" method="post">
                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                            <input type="hidden" name="offeringId" value="${selectedOffering.id}">

                            <div class="table-responsive">
                                <table class="table table-bordered table-hover align-middle" id="gradesTable">
                                    <caption class="visually-hidden">Enter grades for enrolled students</caption>
                                    <thead class="table-dark">
                                        <tr>
                                            <th scope="col">Student ID</th>
                                            <th scope="col">Full Name</th>
                                            <th scope="col">Score (0-100)</th>
                                            <th scope="col">Letter Grade</th>
                                            <th scope="col">Remarks</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${enrollments}" var="enr">
                                            <tr>
                                                <td class="student-id"><c:out value="${enr.registrationNumber}"/></td>
                                                <td class="student-name"><c:out value="${enr.fullName}"/></td>
                                                <td>
                                                    <input type="number" class="form-control grade-score"
                                                           name="score_${enr.enrollmentId}"
                                                           min="0" max="100" step="0.1"
                                                           value="${enr.currentScore}"
                                                           aria-label="Numeric score for ${fn:escapeXml(enr.fullName)}"
                                                           data-enrollment="${enr.enrollmentId}">
                                                </td>
                                                <td>
                                                    <select class="form-select grade-letter"
                                                            name="gradeLetter_${enr.enrollmentId}"
                                                            aria-label="Letter grade for ${fn:escapeXml(enr.fullName)}"
                                                            data-enrollment="${enr.enrollmentId}">
                                                        <option value="">--</option>
                                                        <option value="A+">A+</option>
                                                        <option value="A">A</option>
                                                        <option value="A-">A-</option>
                                                        <option value="B+">B+</option>
                                                        <option value="B">B</option>
                                                        <option value="B-">B-</option>
                                                        <option value="C+">C+</option>
                                                        <option value="C">C</option>
                                                        <option value="C-">C-</option>
                                                        <option value="D+">D+</option>
                                                        <option value="D">D</option>
                                                        <option value="F">F</option>
                                                    </select>
                                                </td>
                                                <td>
                                                    <input type="text" class="form-control"
                                                           name="remarks_${enr.enrollmentId}"
                                                           maxlength="200"
                                                           value="${fn:escapeXml(enr.currentRemarks)}"
                                                           aria-label="Remarks for ${fn:escapeXml(enr.fullName)}">
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>

                            <!-- Grade Statistics (computed by JS) -->
                            <div class="mb-3 p-3 bg-light rounded" id="statsContainer" style="display:none;">
                                <h6>Grade Summary</h6>
                                <div id="statsContent"></div>
                            </div>

                            <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                                <a href="${pageContext.request.contextPath}/instructor/grades" class="btn btn-secondary me-md-2">
                                    <i class="bi bi-x-circle"></i> Cancel
                                </a>
                                <!-- Draft & Final submit -->
                                <button type="submit" name="submitType" value="draft" class="btn btn-outline-primary me-md-2">
                                    <i class="bi bi-save"></i> Save Draft
                                </button>
                                <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#confirmModal" id="finalSubmitBtn">
                                    <i class="bi bi-check-lg"></i> Submit Final Grades
                                </button>
                            </div>

                            <!-- Confirmation Modal -->
                            <div class="modal fade" id="confirmModal" tabindex="-1" aria-labelledby="confirmModalLabel" aria-hidden="true">
                                <div class="modal-dialog modal-lg">
                                    <div class="modal-content">
                                        <div class="modal-header">
                                            <h5 class="modal-title" id="confirmModalLabel">Confirm Grade Submission</h5>
                                            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                                        </div>
                                        <div class="modal-body" id="modalStats"></div>
                                        <div class="modal-footer">
                                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                                            <button type="submit" class="btn btn-primary" id="confirmSubmitBtn" name="submitType" value="final">
                                                <i class="bi bi-check-lg"></i> Confirm & Submit Final
                                            </button>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </form>
                    </c:if>
                    <c:if test="${empty enrollments}">
                        <div class="alert alert-info">No students enrolled in this offering.</div>
                    </c:if>
                </c:if>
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
        (function() {
            const gradeForm = document.getElementById('gradeForm');
            if (!gradeForm) return; // no enrollments, no form

            // ---------- Grading scale ----------
            function scoreToLetter(score) {
                if (isNaN(score)) return '';
                if (score >= 90) return 'A+';
                if (score >= 85) return 'A';
                if (score >= 80) return 'A-';
                if (score >= 77) return 'B+';
                if (score >= 73) return 'B';
                if (score >= 70) return 'B-';
                if (score >= 67) return 'C+';
                if (score >= 63) return 'C';
                if (score >= 60) return 'C-';
                if (score >= 57) return 'D+';
                if (score >= 50) return 'D';
                return 'F';
            }

            // Attach auto‑letter update to every score input
            document.querySelectorAll('.grade-score').forEach(function(scoreInput) {
                const enrollmentId = scoreInput.dataset.enrollment;
                const letterSelect = document.querySelector('select[name="gradeLetter_' + enrollmentId + '"]');

                function updateLetter() {
                    if (!letterSelect) return;
                    const val = parseFloat(scoreInput.value);
                    letterSelect.value = scoreToLetter(val);
                }

                scoreInput.addEventListener('input', updateLetter);
                // Initial update from pre‑populated value
                updateLetter();
            });

            // ---------- Student search ----------
            const searchBox = document.getElementById('studentSearch');
            if (searchBox) {
                searchBox.addEventListener('input', function() {
                    const query = this.value.toLowerCase();
                    document.querySelectorAll('#gradesTable tbody tr').forEach(function(row) {
                        const name = row.querySelector('.student-name').textContent.toLowerCase();
                        const id = row.querySelector('.student-id').textContent.toLowerCase();
                        row.style.display = (name.includes(query) || id.includes(query)) ? '' : 'none';
                    });
                });
            }

            // ---------- Statistics & Confirmation Modal ----------
            function computeStats() {
                const scores = [];
                document.querySelectorAll('.grade-score').forEach(function(input) {
                    const v = parseFloat(input.value);
                    if (!isNaN(v)) scores.push(v);
                });
                const total = document.querySelectorAll('.grade-score').length;
                const graded = scores.length;
                const missing = total - graded;
                const avg = graded ? (scores.reduce((a,b) => a+b, 0) / graded).toFixed(1) : 0;
                const max = graded ? Math.max(...scores) : 0;
                const min = graded ? Math.min(...scores) : 0;

                // Distribution
                const dist = {};
                document.querySelectorAll('.grade-letter').forEach(function(sel) {
                    const val = sel.value;
                    if (val) dist[val] = (dist[val] || 0) + 1;
                });

                let html = '<p><strong>Course:</strong> ${fn:escapeXml(selectedOffering.courseCode)} - ${fn:escapeXml(selectedOffering.courseTitle)}</p>';
                html += '<p><strong>Semester:</strong> ${fn:escapeXml(selectedOffering.semester)}</p>';
                html += '<hr><p><strong>Students:</strong> ' + total + ' | <strong>Graded:</strong> ' + graded + ' | <strong>Missing:</strong> ' + missing + '</p>';
                html += '<p><strong>Average:</strong> ' + avg + ' | <strong>Highest:</strong> ' + max + ' | <strong>Lowest:</strong> ' + min + '</p>';
                if (missing > 0) html += '<p class="text-warning"><i class="bi bi-exclamation-triangle"></i> ' + missing + ' student(s) have no score entered.</p>';
                html += '<hr><h6>Grade Distribution</h6><ul>';
                if (Object.keys(dist).length === 0) html += '<li>No grades assigned yet.</li>';
                else {
                    Object.keys(dist).sort().forEach(function(g) {
                        html += '<li>' + g + ': ' + dist[g] + '</li>';
                    });
                }
                html += '</ul>';
                return html;
            }

            document.getElementById('confirmModal').addEventListener('show.bs.modal', function() {
                document.getElementById('modalStats').innerHTML = computeStats();
            });

            // Handle the final submit button in modal
            document.getElementById('confirmSubmitBtn').addEventListener('click', function(e) {
                // Submit form with value "final" already set on the button
                // Prevent double submission
                const btn = this;
                btn.disabled = true;
                btn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Submitting...';
                gradeForm.submit();
            });

            // Also handle the "Submit Final Grades" button outside modal (if they use that directly)
            // Actually the button triggers modal, so submission is from modal.
            // The draft button is a normal submit button, no special prevention needed.

        })();
    </script>
</body>
</html>