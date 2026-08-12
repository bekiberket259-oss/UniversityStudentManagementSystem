<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .profile-container { max-width: 700px; margin: 30px auto; }
        .photo-lg {
            width: 180px; height: 180px;
            object-fit: cover; border-radius: 50%;
            border: 3px solid #dee2e6;
        }
        .photo-placeholder {
            width: 180px; height: 180px; border-radius: 50%;
            background-color: #f8f9fa;
            display: inline-flex; align-items: center; justify-content: center;
            border: 3px solid #dee2e6;
        }
        .placeholder-icon { font-size: 4rem; }
        .readonly-icon { font-size: 0.9rem; color: #6c757d; margin-right: 4px; }
    </style>
</head>
<body>
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark">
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/profile/change-password">
                            <i class="bi bi-key" aria-hidden="true"></i> Change Password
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

    <div class="container profile-container">
        <div class="card shadow mb-4">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0"><i class="bi bi-person-circle" aria-hidden="true"></i> My Profile</h4>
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

                <!-- Profile Photo (uses authenticated user, no ID in URL) -->
                <div class="text-center mb-4">
                    <c:choose>
                        <c:when test="${not empty student.photoPath}">
                            <img src="${pageContext.request.contextPath}/student/profile-photo"
                                 alt="Profile photo of ${fn:escapeXml(student.fullName)}"
                                 class="photo-lg"
                                 width="180" height="180"
                                 loading="lazy" decoding="async">
                        </c:when>
                        <c:otherwise>
                            <div class="photo-placeholder" role="img" aria-label="No profile photo available">
                                <i class="bi bi-person-fill placeholder-icon" aria-hidden="true"></i>
                            </div>
                        </c:otherwise>
                    </c:choose>
                    <div class="mt-2">
                        <a href="${pageContext.request.contextPath}/student/upload-photo" class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-camera" aria-hidden="true"></i>
                            <c:choose>
                                <c:when test="${not empty student.photoPath}">Change Photo</c:when>
                                <c:otherwise>Upload Photo</c:otherwise>
                            </c:choose>
                        </a>
                    </div>
                </div>

                <!-- Personal Details (read‑only for students) -->
                <p class="text-muted small mb-3">
                    <i class="bi bi-lock-fill readonly-icon" aria-hidden="true"></i>
                    Personal details are managed by the university and cannot be edited.
                </p>

                <dl class="row mb-0">
                    <dt class="col-sm-5">Registration Number</dt>
                    <dd class="col-sm-7"><c:out value="${student.registrationNumber}"/></dd>

                    <dt class="col-sm-5">Full Name</dt>
                    <dd class="col-sm-7"><c:out value="${student.fullName}"/></dd>

                    <dt class="col-sm-5">Gender</dt>
                    <dd class="col-sm-7"><c:out value="${student.gender}"/></dd>

                    <dt class="col-sm-5">Date of Birth</dt>
                    <dd class="col-sm-7"><c:out value="${student.dob}"/></dd>

                    <dt class="col-sm-5">Email</dt>
                    <dd class="col-sm-7"><c:out value="${student.email}"/></dd>

                    <dt class="col-sm-5">Phone</dt>
                    <dd class="col-sm-7"><c:out value="${student.phone}" default="—"/></dd>

                    <dt class="col-sm-5">Program</dt>
                    <dd class="col-sm-7"><c:out value="${student.program}"/></dd>

                    <dt class="col-sm-5">Department</dt>
                    <dd class="col-sm-7"><c:out value="${student.departmentName}" default="—"/></dd>

                    <dt class="col-sm-5">Campus</dt>
                    <dd class="col-sm-7"><c:out value="${student.campusName}" default="—"/></dd>

                    <dt class="col-sm-5">Academic Year</dt>
                    <dd class="col-sm-7"><c:out value="${student.year}"/></dd>

                    <dt class="col-sm-5">Status</dt>
                    <dd class="col-sm-7">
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
                    </dd>

                    <dt class="col-sm-5">Cumulative GPA</dt>
                    <dd class="col-sm-7"><c:out value="${student.gpa}"/></dd>
                </dl>
            </div>
        </div>

        <!-- Account Security Section -->
        <div class="card shadow">
            <div class="card-header bg-info text-white">
                <h5 class="mb-0"><i class="bi bi-shield-lock" aria-hidden="true"></i> Account Security</h5>
            </div>
            <div class="card-body">
                <dl class="row mb-3">
                    <dt class="col-sm-6">Password</dt>
                    <dd class="col-sm-6">
                        <c:choose>
                            <c:when test="${not empty lastPasswordChange}">
                                Last changed: <c:out value="${lastPasswordChange}"/>
                            </c:when>
                            <c:otherwise>Not available</c:otherwise>
                        </c:choose>
                    </dd>
                </dl>
                <div class="d-flex gap-2">
                    <a href="${pageContext.request.contextPath}/profile/change-password" class="btn btn-warning btn-sm">
                        <i class="bi bi-key" aria-hidden="true"></i> Change Password
                    </a>
                    <!-- Optional MFA placeholder -->
                    <!-- <a href="#" class="btn btn-outline-info btn-sm">Manage MFA</a> -->
                </div>
            </div>
        </div>

        <!-- Back to Dashboard -->
        <div class="mt-3 text-center">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary">
                <i class="bi bi-arrow-left" aria-hidden="true"></i> Back to Dashboard
            </a>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
</body>
</html>