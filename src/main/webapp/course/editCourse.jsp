<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Course - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container {
            max-width: 800px;
            margin: 30px auto;
        }
        .required:after {
            content: " *";
            color: red;
        }
        .char-counter {
            font-size: 0.875rem;
            color: #6c757d;
            text-align: right;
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
                <h4 class="mb-0"><i class="bi bi-pencil-square"></i> Edit Course: <c:out value="${course.code}"/></h4>
            </div>
            <div class="card-body">
                <!-- General error (non‑field) -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert">
                        <i class="bi bi-exclamation-triangle"></i> <c:out value="${error}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <!-- Success message (rare on edit page, but possible) -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>

                <!-- Form – posts to admin URL for consistency -->
                <form action="${pageContext.request.contextPath}/admin/courses/update" method="post"
                      id="editCourseForm" autocomplete="off" novalidate>
                    <!-- CSRF Token (generated server‑side, validated in filter/servlet) -->
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                    <!-- Course ID (hidden, verified server‑side for authorization) -->
                    <input type="hidden" name="courseId" value="${course.id}">
                    <!-- Optimistic locking version -->
                    <input type="hidden" name="version" value="${fn:escapeXml(course.version)}">

                    <!-- Course Code -->
                    <div class="mb-3">
                        <label for="courseCode" class="form-label required">Course Code</label>
                        <input type="text" class="form-control ${not empty errors.code ? 'is-invalid' : ''}"
                               id="courseCode" name="code"
                               maxlength="20" pattern="[A-Za-z0-9][A-Za-z0-9-]{1,19}"
                               autocomplete="off" spellcheck="false"
                               aria-describedby="courseCodeFeedback"
                               value="<c:out value='${not empty param.code ? param.code : course.code}'/>" required>
                        <div id="courseCodeFeedback" class="invalid-feedback">
                            <c:out value="${errors.code}" default="2‑20 characters, letters, numbers, hyphens."/>
                        </div>
                    </div>

                    <!-- Course Title -->
                    <div class="mb-3">
                        <label for="courseName" class="form-label required">Course Title</label>
                        <input type="text" class="form-control ${not empty errors.title ? 'is-invalid' : ''}"
                               id="courseName" name="title"
                               maxlength="100" spellcheck="true"
                               aria-describedby="courseNameFeedback"
                               value="<c:out value='${not empty param.title ? param.title : course.title}'/>" required>
                        <div id="courseNameFeedback" class="invalid-feedback">
                            <c:out value="${errors.title}" default="Title is required (2‑100 characters)."/>
                        </div>
                    </div>

                    <!-- Department -->
                    <div class="mb-3">
                        <label for="departmentId" class="form-label required">Department</label>
                        <select class="form-select ${not empty errors.departmentId ? 'is-invalid' : ''}"
                                id="departmentId" name="departmentId" required
                                aria-describedby="deptFeedback">
                            <option value="">Select Department</option>
                            <c:if test="${not empty departments}">
                                <c:forEach items="${departments}" var="dept">
                                    <option value="${dept.id}"
                                        <c:if test="${dept.id eq departmentId}">selected</c:if>>
                                        <c:out value="${dept.name}"/>
                                    </option>
                                </c:forEach>
                            </c:if>
                        </select>
                        <div id="deptFeedback" class="invalid-feedback">
                            <c:out value="${errors.departmentId}" default="Please select a department."/>
                        </div>
                    </div>

                    <!-- Credits -->
                    <div class="mb-3">
                        <label for="credits" class="form-label required">Credits</label>
                        <input type="number" class="form-control ${not empty errors.credits ? 'is-invalid' : ''}"
                               id="credits" name="credits"
                               min="1" max="10" step="0.5"
                               aria-describedby="creditsFeedback"
                               value="<c:out value='${not empty param.credits ? param.credits : course.credits}'/>" required>
                        <div id="creditsFeedback" class="invalid-feedback">
                            <c:out value="${errors.credits}" default="Credits must be between 1 and 10, in 0.5 increments."/>
                        </div>
                    </div>

                    <!-- Capacity -->
                    <div class="mb-3">
                        <label for="capacity" class="form-label">Capacity</label>
                        <input type="number" class="form-control ${not empty errors.capacity ? 'is-invalid' : ''}"
                               id="capacity" name="capacity"
                               min="0" max="10000"
                               aria-describedby="capacityFeedback"
                               value="<c:out value='${not empty param.capacity ? param.capacity : course.capacity}'/>">
                        <div id="capacityFeedback" class="invalid-feedback">
                            <c:out value="${errors.capacity}" default="Capacity must be between 0 and 10,000."/>
                        </div>
                    </div>

                    <!-- Active Status -->
                    <div class="mb-3 form-check">
                        <input type="checkbox" class="form-check-input" id="active" name="active"
                               <c:if test="${not empty param.active ? param.active eq 'on' : course.active}">checked</c:if>>
                        <label class="form-check-label" for="active">Active</label>
                        <div id="activeWarning" class="form-text text-warning" style="display:none;">
                            <i class="bi bi-exclamation-triangle"></i> Deactivating this course will prevent new enrollments. Existing records remain unchanged.
                        </div>
                    </div>

                    <!-- Description (with character counter) -->
                    <div class="mb-3">
                        <label for="description" class="form-label">Description</label>
                        <textarea class="form-control ${not empty errors.description ? 'is-invalid' : ''}"
                                  id="description" name="description"
                                  rows="3" maxlength="500" spellcheck="true"
                                  aria-describedby="descCounter descriptionFeedback"><c:out value="${not empty param.description ? param.description : course.description}"/></textarea>
                        <div id="descCounter" class="char-counter" aria-live="polite">
                            <span id="descCount">0</span>/500
                        </div>
                        <div id="descriptionFeedback" class="invalid-feedback">
                            <c:out value="${errors.description}" default="Description must be at most 500 characters."/>
                        </div>
                    </div>

                    <!-- Syllabus URL -->
                    <div class="mb-3">
                        <label for="syllabus" class="form-label">Syllabus URL</label>
                        <input type="url" class="form-control ${not empty errors.syllabusUrl ? 'is-invalid' : ''}"
                               id="syllabus" name="syllabusUrl"
                               maxlength="500" inputmode="url"
                               aria-describedby="syllabusFeedback"
                               value="<c:out value='${not empty param.syllabusUrl ? param.syllabusUrl : course.syllabusUrl}'/>">
                        <div id="syllabusFeedback" class="invalid-feedback">
                            <c:out value="${errors.syllabusUrl}" default="Only HTTPS URLs allowed, max 500 characters."/>
                        </div>
                    </div>

                    <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                        <a href="${pageContext.request.contextPath}/admin/courses" class="btn btn-secondary me-md-2">
                            <i class="bi bi-x-circle"></i> Cancel
                        </a>
                        <button type="submit" class="btn btn-primary" id="submitBtn"
                                aria-label="Update course">
                            <i class="bi bi-save"></i> Update Course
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

    <!-- Bootstrap JS (consider moving to a shared layout) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Page‑specific JavaScript (eventually move to external file /js/admin/course-edit.js) -->
    <script>
        const FORM = document.getElementById('editCourseForm');
        const SUBMIT_BTN = document.getElementById('submitBtn');
        const ACTIVE_CHECKBOX = document.getElementById('active');
        const ACTIVE_WARNING = document.getElementById('activeWarning');

        // Character counter
        const descField = document.getElementById('description');
        const descCount = document.getElementById('descCount');
        function updateCharCount() {
            descCount.textContent = descField.value.length;
        }
        descField.addEventListener('input', updateCharCount);
        updateCharCount();

        // Deactivation warning
        function toggleActiveWarning() {
            ACTIVE_WARNING.style.display = ACTIVE_CHECKBOX.checked ? 'none' : 'block';
        }
        ACTIVE_CHECKBOX.addEventListener('change', toggleActiveWarning);
        toggleActiveWarning(); // initial state

        // Client‑side validation (do not trust – server must re‑validate)
        FORM.addEventListener('submit', function(e) {
            if (!FORM.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
                FORM.classList.add('was-validated');
                return;
            }
            // Prevent double submit
            SUBMIT_BTN.disabled = true;
            SUBMIT_BTN.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Updating...';
        });

        // Real‑time validation styling
        FORM.querySelectorAll('input, select, textarea').forEach(function(input) {
            input.addEventListener('blur', function() {
                if (!this.checkValidity()) {
                    this.classList.add('is-invalid');
                } else {
                    this.classList.remove('is-invalid');
                }
            });
            input.addEventListener('input', function() {
                if (this.classList.contains('is-invalid') && this.checkValidity()) {
                    this.classList.remove('is-invalid');
                }
            });
        });
    </script>
</body>
</html>