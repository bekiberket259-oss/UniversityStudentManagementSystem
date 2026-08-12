<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="adminUsers" scope="request"/>
<c:set var="pageTitle" value="User Management" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-users me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <a href="${ctx}/admin/users?action=add" class="btn btn-dmu">
            <i class="fas fa-user-plus me-1" aria-hidden="true"></i> Add User
        </a>
    </div>

    <%-- Server‑side messages --%>
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success alert-dismissible fade show" role="alert">
            <i class="fas fa-check-circle" aria-hidden="true"></i> <c:out value="${successMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger alert-dismissible fade show" role="alert">
            <i class="fas fa-exclamation-circle" aria-hidden="true"></i> <c:out value="${errorMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>

    <!-- Quick stats -->
    <div class="row mb-3">
        <div class="col-md-3 col-6 mb-2">
            <div class="border rounded p-2 text-center bg-light">
                <div class="small text-muted">Total</div>
                <div class="fw-bold fs-5"><c:out value="${totalUsers}"/></div>
            </div>
        </div>
        <div class="col-md-3 col-6 mb-2">
            <div class="border rounded p-2 text-center bg-light">
                <div class="small text-muted">Active</div>
                <div class="fw-bold fs-5 text-success"><c:out value="${activeCount}"/></div>
            </div>
        </div>
        <div class="col-md-3 col-6 mb-2">
            <div class="border rounded p-2 text-center bg-light">
                <div class="small text-muted">Locked</div>
                <div class="fw-bold fs-5 text-danger"><c:out value="${lockedCount}"/></div>
            </div>
        </div>
        <div class="col-md-3 col-6 mb-2">
            <div class="border rounded p-2 text-center bg-light">
                <div class="small text-muted">Disabled</div>
                <div class="fw-bold fs-5 text-secondary"><c:out value="${disabledCount}"/></div>
            </div>
        </div>
    </div>

    <!-- Search & Filter -->
    <div class="card mb-3">
        <div class="card-body">
            <form method="get" action="${ctx}/admin/users" class="row g-2 align-items-end">
                <div class="col-12 col-md-3">
                    <label class="form-label small fw-semibold">Search</label>
                    <input type="text" name="search" class="form-control" placeholder="Username, email, name..."
                           value="<c:out value='${param.search}'/>">
                </div>
                <div class="col-12 col-md-2">
                    <label class="form-label small fw-semibold">Role</label>
                    <select name="role" class="form-select">
                        <option value="">All Roles</option>
                        <c:forEach var="roleItem" items="${availableRoles}">
                            <option value="${roleItem.name}"
                                ${param.role == roleItem.name ? 'selected' : ''}>
                                <c:out value="${roleItem.name}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-12 col-md-2">
                    <label class="form-label small fw-semibold">Status</label>
                    <select name="status" class="form-select">
                        <option value="">All</option>
                        <option value="active" ${param.status == 'active' ? 'selected' : ''}>Active</option>
                        <option value="locked" ${param.status == 'locked' ? 'selected' : ''}>Locked</option>
                        <option value="disabled" ${param.status == 'disabled' ? 'selected' : ''}>Disabled</option>
                    </select>
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <button type="submit" class="btn btn-dmu btn-sm w-100">
                        <i class="fas fa-search me-1" aria-hidden="true"></i> Search
                    </button>
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <a href="${ctx}/admin/users" class="btn btn-outline-secondary btn-sm w-100">
                        <i class="fas fa-times me-1" aria-hidden="true"></i> Clear
                    </a>
                </div>
            </form>
        </div>
    </div>

    <!-- Users Table -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <h6 class="mb-0"><i class="fas fa-list me-2" aria-hidden="true"></i>User List</h6>
            <small class="text-muted">
                <c:choose>
                    <c:when test="${not empty totalUsers}">
                        Total: <c:out value="${totalUsers}"/> users
                    </c:when>
                    <c:otherwise>0 users</c:otherwise>
                </c:choose>
            </small>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-striped table-hover mb-0">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Username</th>
                            <th>Email</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>MFA</th>
                            <th>Last Login</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:if test="${not empty users}">
                            <c:forEach var="user" items="${users}">
                                <tr>
                                    <td><c:out value="${user.id}"/></td>
                                    <td><strong><c:out value="${user.username}"/></strong></td>
                                    <td><c:out value="${user.email}"/></td>
                                    <td><span class="badge bg-info text-dark"><c:out value="${user.role}"/></span></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not user.enabled}">
                                                <span class="badge bg-secondary">Disabled</span>
                                            </c:when>
                                            <c:when test="${user.accountLocked}">
                                                <span class="badge bg-danger">Locked</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-success">Active</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${user.mfaEnabled}">
                                                <span class="badge bg-success">Enabled</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-secondary">Disabled</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty user.lastLogin}">
                                                <c:out value="${user.lastLogin}"/>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">Never</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <div class="btn-group btn-group-sm">
                                            <a href="${ctx}/admin/users?action=edit&id=${user.id}"
                                               class="btn btn-outline-primary" title="Edit user" aria-label="Edit user">
                                                <i class="fas fa-edit" aria-hidden="true"></i>
                                            </a>
                                            <c:if test="${user.id ne sessionScope.user.id}">
                                                <c:choose>
                                                    <c:when test="${user.accountLocked}">
                                                        <button type="button" class="btn btn-outline-success unlock-btn"
                                                                data-user-id="${user.id}"
                                                                data-username="<c:out value='${user.username}'/>"
                                                                title="Unlock account" aria-label="Unlock account">
                                                            <i class="fas fa-unlock-alt" aria-hidden="true"></i>
                                                        </button>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <button type="button" class="btn btn-outline-warning lock-btn"
                                                                data-user-id="${user.id}"
                                                                data-username="<c:out value='${user.username}'/>"
                                                                title="Lock account" aria-label="Lock account">
                                                            <i class="fas fa-lock" aria-hidden="true"></i>
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                                <button type="button" class="btn btn-outline-danger delete-user-btn"
                                                        data-user-id="${user.id}"
                                                        data-username="<c:out value='${user.username}'/>"
                                                        title="Delete user" aria-label="Delete user">
                                                    <i class="fas fa-trash-alt" aria-hidden="true"></i>
                                                </button>
                                            </c:if>
                                            <c:if test="${user.id eq sessionScope.user.id}">
                                                <span class="text-muted small" title="Cannot modify yourself">(you)</span>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty users}">
                            <tr>
                                <td colspan="8" class="text-center py-4">
                                    <i class="fas fa-users fa-2x mb-2 text-muted" aria-hidden="true"></i>
                                    <p class="text-muted mb-0">
                                        <c:choose>
                                            <c:when test="${not empty param.search or not empty param.role or not empty param.status}">
                                                No users match your search.
                                            </c:when>
                                            <c:otherwise>
                                                No users found.
                                            </c:otherwise>
                                        </c:choose>
                                    </p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <div class="card-footer d-flex justify-content-between align-items-center flex-wrap">
                <div class="mb-2 mb-md-0">
                    Page <c:out value="${currentPage}"/> of <c:out value="${totalPages}"/>
                </div>
                <nav aria-label="User pagination">
                    <ul class="pagination mb-0">
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage <= 1}">
                                    <span class="page-link" aria-disabled="true">« First</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/users'>
                                        <c:param name='page' value='1'/>
                                        <c:param name='search' value='${param.search}'/>
                                        <c:param name='role' value='${param.role}'/>
                                        <c:param name='status' value='${param.status}'/>
                                    </c:url>">« First</a>
                                </c:otherwise>
                            </c:choose>
                        </li>
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage <= 1}">
                                    <span class="page-link" aria-disabled="true">‹ Prev</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/users'>
                                        <c:param name='page' value='${currentPage - 1}'/>
                                        <c:param name='search' value='${param.search}'/>
                                        <c:param name='role' value='${param.role}'/>
                                        <c:param name='status' value='${param.status}'/>
                                    </c:url>">‹ Prev</a>
                                </c:otherwise>
                            </c:choose>
                        </li>

                        <c:set var="windowSize" value="5"/>
                        <c:set var="startPage" value="${currentPage - (windowSize div 2)}"/>
                        <c:set var="endPage" value="${currentPage + (windowSize div 2)}"/>
                        <c:if test="${startPage < 1}"><c:set var="startPage" value="1"/></c:if>
                        <c:if test="${endPage > totalPages}"><c:set var="endPage" value="${totalPages}"/></c:if>

                        <c:if test="${startPage > 1}">
                            <li class="page-item disabled"><span class="page-link">…</span></li>
                        </c:if>

                        <c:forEach begin="${startPage}" end="${endPage}" var="i">
                            <li class="page-item ${i == currentPage ? 'active' : ''}">
                                <a class="page-link" href="<c:url value='/admin/users'>
                                    <c:param name='page' value='${i}'/>
                                    <c:param name='search' value='${param.search}'/>
                                    <c:param name='role' value='${param.role}'/>
                                    <c:param name='status' value='${param.status}'/>
                                </c:url>"><c:out value="${i}"/></a>
                            </li>
                        </c:forEach>

                        <c:if test="${endPage < totalPages}">
                            <li class="page-item disabled"><span class="page-link">…</span></li>
                        </c:if>

                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage >= totalPages}">
                                    <span class="page-link" aria-disabled="true">Next ›</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/users'>
                                        <c:param name='page' value='${currentPage + 1}'/>
                                        <c:param name='search' value='${param.search}'/>
                                        <c:param name='role' value='${param.role}'/>
                                        <c:param name='status' value='${param.status}'/>
                                    </c:url>">Next ›</a>
                                </c:otherwise>
                            </c:choose>
                        </li>
                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage >= totalPages}">
                                    <span class="page-link" aria-disabled="true">» Last</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/users'>
                                        <c:param name='page' value='${totalPages}'/>
                                        <c:param name='search' value='${param.search}'/>
                                        <c:param name='role' value='${param.role}'/>
                                        <c:param name='status' value='${param.status}'/>
                                    </c:url>">» Last</a>
                                </c:otherwise>
                            </c:choose>
                        </li>
                    </ul>
                </nav>
            </div>
        </c:if>
    </div>
</div>

<%-- Include reusable modals (delete confirmation, generic for edit) --%>
<jsp:include page="/WEB-INF/includes/modals.jsp"/>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<script>
    function escapeHtml(text) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(text));
        return div.innerHTML;
    }

    // Lock user
    document.querySelectorAll('.lock-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var userId = this.getAttribute('data-user-id');
            var username = this.getAttribute('data-username');
            document.getElementById('confirmModalBody').innerHTML =
                'Lock the account of <strong>' + escapeHtml(username) + '</strong>? This will prevent login.';
            document.getElementById('confirmModalYesBtn').onclick = function() {
                submitAction('${ctx}/admin/users/lock', userId);
            };
            var confirmModal = new bootstrap.Modal(document.getElementById('confirmModal'));
            confirmModal.show();
        });
    });

    // Unlock user
    document.querySelectorAll('.unlock-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var userId = this.getAttribute('data-user-id');
            var username = this.getAttribute('data-username');
            document.getElementById('confirmModalBody').innerHTML =
                'Unlock the account of <strong>' + escapeHtml(username) + '</strong>?';
            document.getElementById('confirmModalYesBtn').onclick = function() {
                submitAction('${ctx}/admin/users/unlock', userId);
            };
            var confirmModal = new bootstrap.Modal(document.getElementById('confirmModal'));
            confirmModal.show();
        });
    });

    // Delete user (soft delete / disable)
    document.querySelectorAll('.delete-user-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var userId = this.getAttribute('data-user-id');
            var username = this.getAttribute('data-username');
            document.getElementById('deleteModalBody').innerHTML =
                'Disable the user <strong>' + escapeHtml(username) + '</strong>? The account will no longer be usable.';
            document.getElementById('deleteModalYesBtn').onclick = function() {
                submitAction('${ctx}/admin/users/delete', userId);
            };
            var deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
            deleteModal.show();
        });
    });

    // Helper to submit a POST form with CSRF token
    function submitAction(url, userId) {
        var form = document.createElement('form');
        form.method = 'POST';
        form.action = url;
        var csrfField = document.createElement('input');
        csrfField.type = 'hidden';
        csrfField.name = '_csrf';
        csrfField.value = '${sessionScope.csrfToken}';
        form.appendChild(csrfField);
        var idField = document.createElement('input');
        idField.type = 'hidden';
        idField.name = 'id';
        idField.value = userId;
        form.appendChild(idField);
        document.body.appendChild(form);
        form.submit();
    }
</script>