<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Assign Instructor - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container {
            max-width: 700px;
            margin: 30px auto;
        }
        .required:after {
            content: " *";
            color: red;
        }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
        <div class="container-fluid">
            <a class="navbar-brand" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-mortarboard-fill"></i> UniManage
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="navbarNav">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin/courses">
                            <i class="bi bi-arrow-left"></i> Back to Courses
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin/dashboard">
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

    <!-- Main Content -->
    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0"><i class="bi bi-person-plus"></i> Assign Instructor to Course Offering</h4>
            </div>
            <div class="card-body">
                <!-- Success/Error messages -->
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

                <!-- Field‑level validation errors (if any) -->
                <c:if test="${not empty fieldErrors}">
                    <div class="alert alert-warning">
                        <h6><i class="bi bi-exclamation-diamond"></i> Please correct the following errors:</h6>
                        <ul class="mb-0">
                            <c:forEach items="${fieldErrors}" var="err">
                                <li><c:out value="${err}"/></li>
                            </c:forEach>
                        </ul>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/courses/assignInstructor" method="post"
                      id="assignForm" autocomplete="off" novalidate
                      aria-label="Assign instructor form">
                    <!-- CSRF Token (properly escaped) -->
                    <input type="hidden" name="csrfToken" value="${fn:escapeXml(csrfToken)}">

                    <!-- Course Offering Selection -->
                    <div class="mb-3">
                        <label for="offeringId" class="form-label required">Course Offering</label>
                        <select class="form-select <c:if test='${not empty errors.offeringId}'>is-invalid</c:if>"
                                id="offeringId" name="offeringId" required
                                aria-describedby="offeringIdError">
                            <option value="">-- Select Course Offering --</option>
                            <c:forEach items="${courseOfferings}" var="offering">
                                <option value="${offering.id}"
                                    <c:if test="${offeringId eq offering.id}">selected</c:if>>
                                    <c:out value="${offering.courseCode}"/> - <c:out value="${offering.courseTitle}"/>
                                    (Semester: <c:out value="${offering.semesterName}"/>)
                                    <c:if test="${offering.instructorName != null}">
                                        [Currently: <c:out value="${offering.instructorName}"/>]
                                    </c:if>
                                </option>
                            </c:forEach>
                        </select>
                        <div id="offeringIdError" class="invalid-feedback">
                            <c:out value="${errors.offeringId}" default="Please select a course offering."/>
                        </div>
                    </div>

                    <!-- Instructor Selection -->
                    <div class="mb-3">
                        <label for="instructorId" class="form-label required">Instructor</label>
                        <select class="form-select <c:if test='${not empty errors.instructorId}'>is-invalid</c:if>"
                                id="instructorId" name="instructorId" required
                                aria-describedby="instructorIdError">
                            <option value="">-- Select Instructor --</option>
                            <c:forEach items="${instructors}" var="instr">
                                <option value="${instr.id}"
                                    <c:if test="${instructorId eq instr.id}">selected</c:if>>
                                    <c:out value="${instr.fullName}"/>
                                </option>
                            </c:forEach>
                        </select>
                        <div id="instructorIdError" class="invalid-feedback">
                            <c:out value="${errors.instructorId}" default="Please select an instructor."/>
                        </div>
                    </div>

                    <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                        <button type="reset" class="btn btn-secondary me-md-2" id="resetBtn"
                                aria-label="Reset form selections">
                            <i class="bi bi-arrow-counterclockwise"></i> Reset
                        </button>
                        <button type="submit" class="btn btn-primary" id="submitBtn"
                                aria-label="Assign instructor to selected course offering">
                            <i class="bi bi-person-check"></i> Assign Instructor
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Footer -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <script>
        const FORM = document.getElementById('assignForm');
        const SUBMIT_BTN = document.getElementById('submitBtn');
        const RESET_BTN = document.getElementById('resetBtn');

        // ---------- Reset improvement: remove validation styling ----------
        RESET_BTN.addEventListener('click', function(e) {
            if (!confirm('Are you sure you want to reset the selection?')) {
                e.preventDefault();
                return;
            }
            // Clear validation states after reset
            FORM.classList.remove('was-validated');
            FORM.querySelectorAll('.is-invalid').forEach(function(el) {
                el.classList.remove('is-invalid');
            });
        });

        // ---------- Confirmation step on submit ----------
        FORM.addEventListener('submit', function(e) {
            // Prevent default to add confirmation dialog
            e.preventDefault();

            // Check validity first
            if (!FORM.checkValidity()) {
                FORM.classList.add('was-validated');
                return;
            }

            // Show confirmation with selected instructor and offering names
            const offeringSelect = document.getElementById('offeringId');
            const instructorSelect = document.getElementById('instructorId');
            const offeringText = offeringSelect.options[offeringSelect.selectedIndex].text;
            const instructorText = instructorSelect.options[instructorSelect.selectedIndex].text;

            if (!confirm('Are you sure you want to assign:\n\n' +
                         instructorText + '\nto\n' + offeringText + ' ?')) {
                return;
            }

            // Disable button and show loading state
            SUBMIT_BTN.disabled = true;
            SUBMIT_BTN.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Assigning...';

            // Now submit the form
            FORM.submit();
        });

        // Real-time validation feedback (on change)
        FORM.querySelectorAll('select').forEach(function(select) {
            select.addEventListener('change', function() {
                if (select.checkValidity()) {
                    select.classList.remove('is-invalid');
                } else {
                    select.classList.add('is-invalid');
                }
            });
        });
    </script>
</body>
</html>