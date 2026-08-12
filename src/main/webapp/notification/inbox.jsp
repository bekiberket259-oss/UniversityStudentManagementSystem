<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Notification Inbox - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .table-hover tbody tr:hover { background-color: #f8f9fa; }
        .unread-row { font-weight: bold; }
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

    <div class="container mt-4">
        <h2 class="mb-3">
            <i class="bi bi-bell" aria-hidden="true"></i> Inbox
            <c:if test="${unreadCount > 0}">
                <span class="badge bg-primary rounded-pill ms-2">${unreadCount}</span>
            </c:if>
        </h2>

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

        <!-- Filter and Mark All Read -->
        <div class="d-flex justify-content-between align-items-center mb-3">
            <form class="row g-2" method="get" action="${pageContext.request.contextPath}/notification/inbox">
                <div class="col-auto">
                    <select class="form-select" name="filter">
                        <option value="">All Notifications</option>
                        <option value="unread" ${param.filter == 'unread' ? 'selected' : ''}>Unread</option>
                        <option value="read"   ${param.filter == 'read' ? 'selected' : ''}>Read</option>
                    </select>
                </div>
                <div class="col-auto">
                    <button type="submit" class="btn btn-outline-primary">
                        <i class="bi bi-funnel" aria-hidden="true"></i> Filter
                    </button>
                </div>
            </form>

            <c:if test="${unreadCount > 0}">
                <form action="${pageContext.request.contextPath}/notification/mark-all-read" method="post"
                      id="markAllReadForm">
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                    <button type="submit" class="btn btn-sm btn-outline-secondary">
                        <i class="bi bi-envelope-open" aria-hidden="true"></i> Mark All as Read
                    </button>
                </form>
            </c:if>
        </div>

        <!-- Notification Table -->
        <c:choose>
            <c:when test="${empty notifications}">
                <div class="alert alert-info">
                    <i class="bi bi-info-circle" aria-hidden="true"></i> No notifications found.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle">
                        <caption class="visually-hidden">Notification inbox</caption>
                        <thead class="table-dark">
                            <tr>
                                <th scope="col">From</th>
                                <th scope="col">Message</th>
                                <th scope="col">Date</th>
                                <th scope="col" class="text-center">Status</th>
                                <th scope="col" class="text-center">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${notifications}" var="notif">
                                <tr class="${notif.read ? '' : 'unread-row'}">
                                    <td><c:out value="${notif.senderName}" default="System"/></td>
                                    <td>
                                        <c:if test="${not notif.read}">
                                            <span class="badge bg-primary me-2">New</span>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/notification/view?id=${notif.id}">
                                            <c:out value="${notif.messagePreview}"/>
                                        </a>
                                    </td>
                                    <td>
                                        <time datetime="${notif.isoTimestamp}">
                                            <c:out value="${notif.formattedTimestamp}"/>
                                        </time>
                                    </td>
                                    <td class="text-center">
                                        <c:choose>
                                            <c:when test="${notif.read}">
                                                <span class="badge bg-secondary">Read</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-warning text-dark">Unread</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="text-center">
                                        <c:if test="${not notif.read}">
                                            <form action="${pageContext.request.contextPath}/notification/mark-read" method="post"
                                                  style="display:inline;" class="mark-read-form">
                                                <input type="hidden" name="id" value="${notif.id}">
                                                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                                                <button type="submit" class="btn btn-sm btn-outline-primary"
                                                        title="Mark as read" aria-label="Mark notification as read">
                                                    <i class="bi bi-envelope-open" aria-hidden="true"></i>
                                                </button>
                                            </form>
                                        </c:if>
                                        <form action="${pageContext.request.contextPath}/notification/delete" method="post"
                                              style="display:inline;" class="delete-notification-form">
                                            <input type="hidden" name="id" value="${notif.id}">
                                            <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                                            <button type="submit" class="btn btn-sm btn-outline-danger"
                                                    title="Delete notification" aria-label="Delete notification">
                                                <i class="bi bi-trash" aria-hidden="true"></i>
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination (windowed) -->
                <c:if test="${totalPages > 1}">
                    <c:set var="filterParam" value="${fn:escapeXml(param.filter)}" />
                    <nav aria-label="Inbox pagination">
                        <ul class="pagination justify-content-center">
                            <c:if test="${currentPage > 1}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage - 1}&filter=${filterParam}" aria-label="Previous">«</a>
                                </li>
                            </c:if>

                            <c:set var="startPage" value="${currentPage - 2}"/>
                            <c:set var="endPage" value="${currentPage + 2}"/>
                            <c:if test="${startPage < 1}"><c:set var="startPage" value="1"/><c:set var="endPage" value="${startPage + 4}"/></c:if>
                            <c:if test="${endPage > totalPages}"><c:set var="endPage" value="${totalPages}"/><c:set var="startPage" value="${endPage - 4}"/><c:if test="${startPage < 1}"><c:set var="startPage" value="1"/></c:if></c:if>

                            <c:if test="${startPage > 1}">
                                <li class="page-item"><a class="page-link" href="?page=1&filter=${filterParam}">1</a></li>
                                <c:if test="${startPage > 2}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                            </c:if>

                            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link" href="?page=${i}&filter=${filterParam}" <c:if test="${i == currentPage}">aria-current="page"</c:if>>${i}</a>
                                </li>
                            </c:forEach>

                            <c:if test="${endPage < totalPages}">
                                <c:if test="${endPage < totalPages - 1}"><li class="page-item disabled"><span class="page-link">…</span></li></c:if>
                                <li class="page-item"><a class="page-link" href="?page=${totalPages}&filter=${filterParam}">${totalPages}</a></li>
                            </c:if>

                            <c:if test="${currentPage < totalPages}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage + 1}&filter=${filterParam}" aria-label="Next">»</a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (remove if loaded globally) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>

    <!-- Event-driven confirmation, no inline onclick -->
    <script>
        (function() {
            // Delete notification confirmation
            document.querySelectorAll('.delete-notification-form').forEach(function(form) {
                form.addEventListener('submit', function(event) {
                    if (!confirm('Delete this notification?')) {
                        event.preventDefault();
                    }
                });
            });

            // Optional: mark-all-read confirmation (simple)
            var markAllForm = document.getElementById('markAllReadForm');
            if (markAllForm) {
                markAllForm.addEventListener('submit', function(event) {
                    if (!confirm('Mark all notifications as read?')) {
                        event.preventDefault();
                    }
                });
            }
        })();
    </script>
</body>
</html>