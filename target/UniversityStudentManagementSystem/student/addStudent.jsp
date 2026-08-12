<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add Student - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 800px; margin: 30px auto; }
        .required:after { content: " *"; color: red; }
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/admin/students">
                            <i class="bi bi-arrow-left"></i> Back to Students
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

    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-success text-white">
                <h4 class="mb-0"><i class="bi bi-person-plus me-1" aria-hidden="true"></i> Add New Student</h4>
            </div>
            <div class="card-body">
                <!-- Success Message -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert" aria-live="polite">
                        <i class="bi bi-check-circle me-1" aria-hidden="true"></i>
                        <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- Error Message -->
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="assertive">
                        <i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i>
                        <c:out value="${errorMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/students/add" method="post"
                      id="addStudentForm" autocomplete="off" novalidate>
                    <!-- CSRF Token -->
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                    <!-- Registration Number + Full Name -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="registrationNumber" class="form-label required">Registration Number</label>
                            <input type="text"
                                   class="form-control ${not empty errors.registrationNumber ? 'is-invalid' : ''}"
                                   id="registrationNumber" name="registrationNumber"
                                   maxlength="20" minlength="3"
                                   placeholder="e.g. UR/2026/001"
                                   value="${fn:escapeXml(param.registrationNumber)}"
                                   autocomplete="off" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.registrationNumber}" default="Registration number is required (3‑20 characters)."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="fullName" class="form-label required">Full Name</label>
                            <input type="text"
                                   class="form-control ${not empty errors.fullName ? 'is-invalid' : ''}"
                                   id="fullName" name="fullName"
                                   maxlength="100" minlength="2"
                                   placeholder="John Doe"
                                   value="${fn:escapeXml(param.fullName)}"
                                   autocomplete="name" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.fullName}" default="Full name is required (2‑100 characters)."/>
                            </div>
                        </div>
                    </div>

                    <!-- Gender + DOB -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="gender" class="form-label required">Gender</label>
                            <select class="form-select ${not empty errors.gender ? 'is-invalid' : ''}"
                                    id="gender" name="gender" required>
                                <option value="">Select Gender</option>
                                <option value="Male"   ${param.gender eq 'Male' ? 'selected' : ''}>Male</option>
                                <option value="Female" ${param.gender eq 'Female' ? 'selected' : ''}>Female</option>
                                <option value="Other"  ${param.gender eq 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.gender}" default="Please select a gender."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="dob" class="form-label required">Date of Birth</label>
                            <input type="date"
                                   class="form-control ${not empty errors.dob ? 'is-invalid' : ''}"
                                   id="dob" name="dob"
                                   value="${fn:escapeXml(param.dob)}" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.dob}" default="A valid date of birth is required."/>
                            </div>
                        </div>
                    </div>

                    <!-- Email + Phone -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="email" class="form-label required">Email</label>
                            <input type="email"
                                   class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                                   id="email" name="email"
                                   maxlength="100"
                                   placeholder="student@university.edu"
                                   value="${fn:escapeXml(param.email)}"
                                   autocomplete="email" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.email}" default="A valid email address is required."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="phone" class="form-label">Phone</label>
                            <input type="tel"
                                   class="form-control ${not empty errors.phone ? 'is-invalid' : ''}"
                                   id="phone" name="phone"
                                   maxlength="20"
                                   placeholder="Optional"
                                   value="${fn:escapeXml(param.phone)}"
                                   autocomplete="tel" inputmode="tel">
                            <div class="invalid-feedback">
                                <c:out value="${errors.phone}" default="Invalid phone number."/>
                            </div>
                        </div>
                    </div>

                    <!-- Department + Campus -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="departmentId" class="form-label required">Department</label>
                            <select class="form-select ${not empty errors.departmentId ? 'is-invalid' : ''}"
                                    id="departmentId" name="departmentId" required>
                                <option value="">Select Department</option>
                                <c:forEach items="${departments}" var="dept">
                                    <option value="${dept.id}" ${param.departmentId eq dept.id ? 'selected' : ''}>
                                        <c:out value="${dept.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.departmentId}" default="Please select a valid department."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="campusId" class="form-label required">Campus</label>
                            <select class="form-select ${not empty errors.campusId ? 'is-invalid' : ''}"
                                    id="campusId" name="campusId" required>
                                <option value="">Select Campus</option>
                                <c:forEach items="${campuses}" var="campus">
                                    <option value="${campus.id}" ${param.campusId eq campus.id ? 'selected' : ''}>
                                        <c:out value="${campus.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.campusId}" default="Please select a valid campus."/>
                            </div>
                        </div>
                    </div>

                    <!-- Program + Academic Year -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="program" class="form-label required">Program</label>
                            <input type="text"
                                   class="form-control ${not empty errors.program ? 'is-invalid' : ''}"
                                   id="program" name="program"
                                   maxlength="100" minlength="2"
                                   placeholder="e.g. BSc Computer Science"
                                   value="${fn:escapeXml(param.program)}" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.program}" default="Program is required."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="year" class="form-label required">Academic Year</label>
                            <select class="form-select ${not empty errors.year ? 'is-invalid' : ''}"
                                    id="year" name="year" required>
                                <option value="">Select Year</option>
                                <c:forEach begin="1" end="6" var="yearOption">
                                    <option value="${yearOption}" ${param.year eq yearOption ? 'selected' : ''}>
                                        Year ${yearOption}
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.year}" default="Please select a valid academic year."/>
                            </div>
                        </div>
                    </div>

                    <!-- Buttons -->
                    <div class="d-flex flex-column flex-md-row justify-content-md-end gap-2 mt-4">
                        <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">
                            <i class="bi bi-x-circle me-1" aria-hidden="true"></i> Cancel
                        </a>
                        <button type="submit" class="btn btn-success" id="submitBtn">
                            <i class="bi bi-save me-1" aria-hidden="true"></i> Save Student
                        </button>
                    </div>
                </form>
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
        (function () {
            'use strict';
            const form = document.getElementById('addStudentForm');
            const submitBtn = document.getElementById('submitBtn');
            if (!form || !submitBtn) return;

            form.addEventListener('submit', function (event) {
                if (!form.checkValidity()) {
                    event.preventDefault();
                    event.stopPropagation();
                    form.classList.add('was-validated');
                    const firstInvalid = form.querySelector(':invalid');
                    if (firstInvalid) firstInvalid.focus();
                    return;
                }

                if (submitBtn.dataset.submitting === 'true') {
                    event.preventDefault();
                    return;
                }
                submitBtn.dataset.submitting = 'true';
                submitBtn.disabled = true;
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-1" ' +
                    'role="status" aria-hidden="true"></span>Saving...';
            });

            // Live validation styling
            form.querySelectorAll('input, select, textarea').forEach(function (field) {
                field.addEventListener('blur', function () {
                    if (this.checkValidity()) {
                        this.classList.remove('is-invalid');
                        this.classList.add('is-valid');
                    } else {
                        this.classList.remove('is-valid');
                        this.classList.add('is-invalid');
                    }
                });
                field.addEventListener('input', function () {
                    if (this.checkValidity()) {
                        this.classList.remove('is-invalid');
                    }
                });
            });
        })();
    </script>
</body>
</html>