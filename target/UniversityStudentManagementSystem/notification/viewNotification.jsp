<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>
        <c:out value="${notification.title}" default="Notification"/> — UniManage
    </title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .container-narrow { max-width: 720px; margin: 30px auto; }
        .notification-message {
            white-space: pre-wrap;
            overflow-wrap: anywhere;
            line-height: 1.7;
        }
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
                        <a class="nav-link text-danger" href="${pageContext.request.contextPath}/logout">
                            <i class="bi bi-box-arrow-right" aria-hidden="true"></i> Logout
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </nav>

    <div class="container container-narrow">
        <div class="card shadow-sm">
            <!-- Header -->
            <div class="card-header d-flex justify-content-between align-items-center">
                <h2 class="h4 mb-0">
                    <i class="bi bi-bell" aria-hidden="true"></i>
                    <c:out value="${notification.title}" default="Notification"/>
                </h2>
                <c:choose>
                    <c:when test="${notification.read}">
                        <span class="badge bg-secondary">Read</span>
                    </c:when>
                    <c:otherwise>
                        <span class="badge bg-primary">New</span>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card-body">
                <!-- Sender / Metadata -->
                <div class="mb-4">
                    <div class="mb-2">
                        <strong>From:</strong>
                        <c:out value="${notification.senderName}" default="System"/>
                    </div>
                    <div class="text-muted">
                        <i class="bi bi-clock" aria-hidden="true"></i>
                        <time datetime="${notification.isoTimestamp}">
                            <c:out value="${notification.formattedTimestamp}"/>
                        </time>
                    </div>
                </div>

                <hr>

                <!-- Message -->
                <div class="notification-message mb-4" aria-label="Notification message">
                    <c:out value="${notification.fullMessage}"/>
                </div>

                <!-- Actions -->
                <div class="d-flex flex-wrap gap-2">
                    <a href="${pageContext.request.contextPath}/notification/inbox"
                       class="btn btn-outline-secondary">
                        <i class="bi bi-arrow-left" aria-hidden="true"></i>
                        Back to Inbox
                    </a>

                    <form action="${pageContext.request.contextPath}/notification/delete"
                          method="post"
                          class="d-inline delete-notification-form">
                        <input type="hidden" name="id" value="${notification.id}">
                        <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                        <button type="submit" class="btn btn-outline-danger"
                                title="Delete notification" aria-label="Delete notification">
                            <i class="bi bi-trash" aria-hidden="true"></i>
                            Delete
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (should be moved to a shared layout) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Delete confirmation (no inline onclick) -->
    <script>
        document.querySelector('.delete-notification-form')?.addEventListener('submit', function(event) {
            if (!confirm('Delete this notification?')) {
                event.preventDefault();
            }
        });
    </script>
</body>
</html>