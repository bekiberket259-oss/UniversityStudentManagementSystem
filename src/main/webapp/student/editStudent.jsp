<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Student - University Student Management</title>
    <!-- Self‑host Bootstrap in production; use CDN with SRI for now -->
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
            <div class="card-header bg-warning text-dark">
                <h4 class="mb-0">
                    <i class="bi bi-pencil-square me-1" aria-hidden="true"></i>
                    Edit Student
                </h4>
            </div>
            <div class="card-body">
                <!-- Success Message (after redirect) -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert" aria-live="polite">
                        <i class="bi bi-check-circle me-1" aria-hidden="true"></i>
                        <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>
                <!-- General Error -->
                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger alert-dismissible fade show" role="alert" aria-live="assertive">
                        <i class="bi bi-exclamation-triangle me-1" aria-hidden="true"></i>
                        <c:out value="${errorMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <form action="${pageContext.request.contextPath}/admin/students/edit" method="post"
                      id="editStudentForm" autocomplete="off" novalidate>
                    <!-- CSRF Token (validated server‑side) -->
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                    <!-- Student ID – treated as untrusted by the server -->
                    <input type="hidden" name="id" value="<c:out value='${student.id}'/>">
                    <!-- Optimistic locking version -->
                    <input type="hidden" name="version" value="<c:out value='${student.version}'/>">

                    <!-- Registration Number (read‑only) -->
                    <div class="mb-3">
                        <label for="registrationNumber" class="form-label">Registration Number</label>
                        <input type="text" class="form-control" id="registrationNumber"
                               value="<c:out value='${student.registrationNumber}'/>" readonly
                               aria-describedby="regNote">
                        <small id="regNote" class="text-muted">Registration number cannot be changed.</small>
                    </div>

                    <!-- Full Name & Gender -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="fullName" class="form-label required">Full Name</label>
                            <input type="text"
                                   class="form-control ${not empty errors.fullName ? 'is-invalid' : ''}"
                                   id="fullName" name="fullName"
                                   maxlength="100" minlength="2"
                                   value="<c:out value='${not empty param.fullName ? param.fullName : student.fullName}'/>"
                                   autocomplete="name" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.fullName}" default="Full name is required (2‑100 characters)."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="gender" class="form-label required">Gender</label>
                            <select class="form-select ${not empty errors.gender ? 'is-invalid' : ''}"
                                    id="gender" name="gender" required>
                                <option value="">Select Gender</option>
                                <c:set var="selGender" value="${not empty param.gender ? param.gender : student.gender}" />
                                <option value="Male"   ${selGender eq 'Male' ? 'selected' : ''}>Male</option>
                                <option value="Female" ${selGender eq 'Female' ? 'selected' : ''}>Female</option>
                                <option value="Other"  ${selGender eq 'Other' ? 'selected' : ''}>Other</option>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.gender}" default="Please select a gender."/>
                            </div>
                        </div>
                    </div>

                    <!-- Date of Birth & Email -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="dob" class="form-label required">Date of Birth</label>
                            <input type="date"
                                   class="form-control ${not empty errors.dob ? 'is-invalid' : ''}"
                                   id="dob" name="dob"
                                   value="<c:out value='${not empty param.dob ? param.dob : student.dob}'/>" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.dob}" default="A valid date of birth is required."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="email" class="form-label required">Email</label>
                            <input type="email"
                                   class="form-control ${not empty errors.email ? 'is-invalid' : ''}"
                                   id="email" name="email"
                                   maxlength="100"
                                   value="<c:out value='${not empty param.email ? param.email : student.email}'/>"
                                   autocomplete="email" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.email}" default="A valid email address is required."/>
                            </div>
                        </div>
                    </div>

                    <!-- Phone & Program -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="phone" class="form-label">Phone</label>
                            <input type="tel"
                                   class="form-control ${not empty errors.phone ? 'is-invalid' : ''}"
                                   id="phone" name="phone"
                                   maxlength="20"
                                   value="<c:out value='${not empty param.phone ? param.phone : student.phone}'/>"
                                   autocomplete="tel" inputmode="tel">
                            <div class="invalid-feedback">
                                <c:out value="${errors.phone}" default="Invalid phone number."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="program" class="form-label required">Program</label>
                            <input type="text"
                                   class="form-control ${not empty errors.program ? 'is-invalid' : ''}"
                                   id="program" name="program"
                                   maxlength="100" minlength="2"
                                   value="<c:out value='${not empty param.program ? param.program : student.program}'/>" required>
                            <div class="invalid-feedback">
                                <c:out value="${errors.program}" default="Program is required."/>
                            </div>
                        </div>
                    </div>

                    <!-- Department & Campus -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="departmentId" class="form-label required">Department</label>
                            <select class="form-select ${not empty errors.departmentId ? 'is-invalid' : ''}"
                                    id="departmentId" name="departmentId" required>
                                <option value="">Select Department</option>
                                <c:forEach items="${departments}" var="dept">
                                    <option value="${dept.id}"
                                            ${(not empty param.departmentId ? param.departmentId : student.departmentId) eq dept.id ? 'selected' : ''}>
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
                                    <option value="${campus.id}"
                                            ${(not empty param.campusId ? param.campusId : student.campusId) eq campus.id ? 'selected' : ''}>
                                        <c:out value="${campus.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.campusId}" default="Please select a valid campus."/>
                            </div>
                        </div>
                    </div>

                    <!-- Academic Year & Status -->
                    <div class="row mb-3">
                        <div class="col-md-6">
                            <label for="year" class="form-label required">Academic Year</label>
                            <select class="form-select ${not empty errors.year ? 'is-invalid' : ''}"
                                    id="year" name="year" required>
                                <option value="">Select Year</option>
                                <c:forEach begin="1" end="6" var="yearOption">
                                    <option value="${yearOption}"
                                            ${(not empty param.year ? param.year : student.year) eq yearOption ? 'selected' : ''}>
                                        Year ${yearOption}
                                    </option>
                                </c:forEach>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.year}" default="Please select a valid academic year."/>
                            </div>
                        </div>
                        <div class="col-md-6">
                            <label for="status" class="form-label required">Status</label>
                            <select class="form-select ${not empty errors.status ? 'is-invalid' : ''}"
                                    id="status" name="status" required>
                                <option value="">Select Status</option>
                                <c:set var="selStatus" value="${not empty param.status ? param.status : student.status}" />
                                <option value="ACTIVE"    ${selStatus eq 'ACTIVE' ? 'selected' : ''}>Active</option>
                                <option value="INACTIVE"  ${selStatus eq 'INACTIVE' ? 'selected' : ''}>Inactive</option>
                                <option value="GRADUATED" ${selStatus eq 'GRADUATED' ? 'selected' : ''}>Graduated</option>
                                <option value="SUSPENDED" ${selStatus eq 'SUSPENDED' ? 'selected' : ''}>Suspended</option>
                            </select>
                            <div class="invalid-feedback">
                                <c:out value="${errors.status}" default="Please select a valid status."/>
                            </div>
                        </div>
                    </div>

                    <!-- Buttons -->
                    <div class="d-flex flex-column flex-md-row justify-content-md-end gap-2 mt-4">
                        <a href="${pageContext.request.contextPath}/admin/students" class="btn btn-secondary">
                            <i class="bi bi-x-circle me-1" aria-hidden="true"></i> Cancel
                        </a>
                        <button type="submit" class="btn btn-warning" id="submitBtn">
                            <i class="bi bi-save me-1" aria-hidden="true"></i> Update Student
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Footer (should ideally be in a shared layout) -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (self‑host for production) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
    <script>
        (function () {
            'use strict';
            const form = document.getElementById('editStudentForm');
            const submitBtn = document.getElementById('submitBtn');
            if (!form || !submitBtn) return;

            const originalHtml = submitBtn.innerHTML;

            form.addEventListener('submit', function (event) {
                // Remove previous validation styling
                form.classList.remove('was-validated');

                if (!form.checkValidity()) {
                    event.preventDefault();
                    event.stopPropagation();
                    form.classList.add('was-validated');

                    const firstInvalid = form.querySelector(':invalid');
                    if (firstInvalid) {
                        firstInvalid.focus();
                    }
                    return;
                }

                // Prevent duplicate submission
                if (submitBtn.dataset.submitting === 'true') {
                    event.preventDefault();
                    return;
                }

                submitBtn.dataset.submitting = 'true';
                submitBtn.disabled = true;
                submitBtn.innerHTML =
                    '<span class="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true"></span>Updating...';
            });

            // Real‑time validation styling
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