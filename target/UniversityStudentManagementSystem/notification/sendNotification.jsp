<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Send Notification - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 700px; margin: 30px auto; }
        .required:after { content: " *"; color: red; }
    </style>
</head>
<body>
    <!-- Navigation Bar -->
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/notification/inbox">
                            <i class="bi bi-bell" aria-hidden="true"></i> Inbox
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link active" href="${pageContext.request.contextPath}/notification/send">
                            <i class="bi bi-send" aria-hidden="true"></i> Send Notification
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
                <h4 class="mb-0">
                    <i class="bi bi-send" aria-hidden="true"></i> Send Notification
                </h4>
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

                <form action="${pageContext.request.contextPath}/notification/send" method="post"
                      id="sendForm" autocomplete="off" novalidate>
                    <!-- CSRF Token -->
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                    <!-- Recipients -->
                    <div class="mb-3">
                        <label for="userIds" class="form-label required">Recipients</label>
                        <textarea class="form-control${not empty errors.userIds ? ' is-invalid' : ''}"
                                  id="userIds" name="userIds" rows="3" maxlength="5000"
                                  placeholder="Enter user IDs separated by commas"
                                  aria-describedby="userIdsHelp userIdsFeedback"
                                  aria-required="true" required><c:out value="${param.userIds}"/></textarea>
                        <div id="userIdsHelp" class="form-text">Enter up to 100 valid user IDs separated by commas.</div>
                        <div id="userIdsFeedback" class="invalid-feedback">
                            <c:out value="${errors.userIds}" default="Please enter at least one valid user ID."/>
                        </div>
                        <div class="form-text">
                            <span id="recipientCount">0</span> recipients
                        </div>
                    </div>

                    <!-- Title -->
                    <div class="mb-3">
                        <label for="title" class="form-label required">Title</label>
                        <input type="text" class="form-control${not empty errors.title ? ' is-invalid' : ''}"
                               id="title" name="title" maxlength="100"
                               value="<c:out value='${param.title}'/>"
                               placeholder="e.g., Registration deadline extended"
                               aria-describedby="titleFeedback"
                               aria-required="true" required>
                        <div id="titleFeedback" class="invalid-feedback">
                            <c:out value="${errors.title}" default="Title is required (max 100 characters)."/>
                        </div>
                    </div>

                    <!-- Message -->
                    <div class="mb-3">
                        <label for="message" class="form-label required">Message</label>
                        <textarea class="form-control${not empty errors.message ? ' is-invalid' : ''}"
                                  id="message" name="message" rows="6" maxlength="2000"
                                  placeholder="Enter the notification message..."
                                  aria-describedby="messageFeedback charHelp"
                                  aria-required="true" required><c:out value="${param.message}"/></textarea>
                        <div id="messageFeedback" class="invalid-feedback">
                            <c:out value="${errors.message}" default="Message is required (max 2000 characters)."/>
                        </div>
                        <div id="charHelp" class="text-end text-muted small mt-1" aria-live="polite">
                            <span id="charCount">0</span> / 2000
                        </div>
                    </div>

                    <!-- Actions -->
                    <div class="d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/notification/inbox" class="btn btn-secondary">
                            <i class="bi bi-x-circle" aria-hidden="true"></i> Cancel
                        </a>
                        <button type="submit" class="btn btn-info" id="submitBtn">
                            <i class="bi bi-send" aria-hidden="true"></i> Send Notification
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Footer (if not already in shared layout) -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (remove if loaded globally) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
    <!-- Page-specific JavaScript (external for CSP) -->
    <script src="${pageContext.request.contextPath}/assets/js/send-notification.js" defer></script>
</body>
</html>