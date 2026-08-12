<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="adminRoles" scope="request"/>
<c:set var="pageTitle" value="Role Management" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-user-tag me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <button type="button" class="btn btn-dmu" id="addRoleBtn">
            <i class="fas fa-plus me-1" aria-hidden="true"></i> Add Role
        </button>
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

    <!-- Roles Table -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <h6 class="mb-0"><i class="fas fa-list me-2" aria-hidden="true"></i>Role List</h6>
            <small class="text-muted">
                <c:choose>
                    <c:when test="${not empty roles}">
                        Total: <c:out value="${fn:length(roles)}"/> roles
                    </c:when>
                    <c:otherwise>0 roles</c:otherwise>
                </c:choose>
            </small>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-striped table-hover mb-0">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Role</th>
                            <th>Description</th>
                            <th>Permissions</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:if test="${not empty roles}">
                            <c:forEach var="role" items="${roles}">
                                <tr>
                                    <td><c:out value="${role.id}"/></td>
                                    <td><strong><c:out value="${role.name}"/></strong></td>
                                    <td><c:out value="${role.description}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty role.permissions}">
                                                <c:forEach var="perm" items="${role.permissions}" varStatus="loop" begin="0" end="2">
                                                    <span class="badge bg-info text-dark"><c:out value="${perm.name}"/></span>
                                                </c:forEach>
                                                <c:if test="${fn:length(role.permissions) > 3}">
                                                    <span class="badge bg-secondary">+${fn:length(role.permissions) - 3} more</span>
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">None</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span class="badge ${role.active ? 'bg-success' : 'bg-secondary'}">
                                            ${role.active ? 'Active' : 'Inactive'}
                                        </span>
                                    </td>
                                    <td>
                                        <div class="btn-group btn-group-sm">
                                            <button type="button" class="btn btn-outline-primary edit-role-btn"
                                                    data-role-id="${role.id}"
                                                    title="Edit role" aria-label="Edit role">
                                                <i class="fas fa-edit" aria-hidden="true"></i>
                                            </button>
                                            <c:if test="${role.systemRole}">
                                                <button type="button" class="btn btn-outline-danger" disabled
                                                        title="System roles cannot be deleted" aria-label="Delete disabled">
                                                    <i class="fas fa-trash-alt" aria-hidden="true"></i>
                                                </button>
                                            </c:if>
                                            <c:if test="${not role.systemRole}">
                                                <button type="button" class="btn btn-outline-danger delete-role-btn"
                                                        data-role-id="${role.id}"
                                                        data-role-name="<c:out value='${role.name}'/>"
                                                        title="Delete role" aria-label="Delete role">
                                                    <i class="fas fa-trash-alt" aria-hidden="true"></i>
                                                </button>
                                            </c:if>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty roles}">
                            <tr>
                                <td colspan="6" class="text-center py-4">
                                    <i class="fas fa-user-tag fa-2x mb-2 text-muted" aria-hidden="true"></i>
                                    <p class="text-muted mb-0">No roles have been defined yet.</p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%-- Reusable modals (generic for add/edit, delete confirmation) --%>
<jsp:include page="/WEB-INF/includes/modals.jsp"/>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<script>
    // Global data from servlet
    var rolesData = <c:out value="${rolesJson}" escapeXml="false" default="[]"/>;
    var allPermissions = <c:out value="${allPermissionsJson}" escapeXml="false" default="[]"/>;

    // Helper: escape HTML
    function escapeHtml(text) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(text));
        return div.innerHTML;
    }

    // Helper: build permission checkboxes grouped by category
    function buildPermissionCheckboxes(selectedIds) {
        if (!allPermissions.length) return '<p class="text-muted">No permissions defined.</p>';

        // Group permissions by category
        var categories = {};
        allPermissions.forEach(function(perm) {
            var cat = perm.category || 'General';
            if (!categories[cat]) categories[cat] = [];
            categories[cat].push(perm);
        });

        var html = '';
        for (var cat in categories) {
            html += '<h6>' + escapeHtml(cat) + ' <a href="#" class="small text-decoration-none select-all-cat" data-category="' + escapeHtml(cat) + '">Select All</a></h6>';
            categories[cat].forEach(function(perm) {
                var checked = selectedIds.indexOf(perm.id) !== -1 ? ' checked' : '';
                html += '<div class="form-check ms-3">';
                html += '<input class="form-check-input perm-checkbox" type="checkbox" name="permissions" value="' + perm.id + '" id="perm_' + perm.id + '"' + checked + '>';
                html += '<label class="form-check-label" for="perm_' + perm.id + '">' + escapeHtml(perm.name) + '</label>';
                html += '</div>';
            });
        }
        return html;
    }

    // Show modal for add/edit
    function showRoleModal(title, role) {
        document.getElementById('modalLabel').textContent = title;
        var bodyHtml = '<form id="roleForm" method="post" action="${ctx}/admin/roles">';
        bodyHtml += '<input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">';
        if (role && role.id) {
            bodyHtml += '<input type="hidden" name="id" value="' + role.id + '">';
            bodyHtml += '<input type="hidden" name="action" value="update">';
        } else {
            bodyHtml += '<input type="hidden" name="action" value="add">';
        }
        bodyHtml += '<div class="mb-3">';
        bodyHtml += '<label for="roleName" class="form-label">Role Name</label>';
        bodyHtml += '<input type="text" class="form-control" id="roleName" name="name" value="' + escapeHtml(role ? role.name : '') + '" required maxlength="50">';
        bodyHtml += '</div>';
        bodyHtml += '<div class="mb-3">';
        bodyHtml += '<label for="roleDescription" class="form-label">Description</label>';
        bodyHtml += '<textarea class="form-control" id="roleDescription" name="description" rows="2" maxlength="500">' + escapeHtml(role ? role.description : '') + '</textarea>';
        bodyHtml += '</div>';
        bodyHtml += '<div class="mb-3">';
        bodyHtml += '<label class="form-label">Permissions</label>';
        bodyHtml += '<div id="permissionsContainer">';
        bodyHtml += buildPermissionCheckboxes(role ? role.permissionIds : []);
        bodyHtml += '</div>';
        bodyHtml += '</div>';
        bodyHtml += '</form>';
        document.getElementById('modalBody').innerHTML = bodyHtml;

        // Attach "Select All" per category
        document.querySelectorAll('.select-all-cat').forEach(function(link) {
            link.addEventListener('click', function(e) {
                e.preventDefault();
                var cat = this.getAttribute('data-category');
                var checkboxes = document.querySelectorAll('.perm-checkbox');
                var allInCat = true;
                // Determine if all are already checked
                checkboxes.forEach(function(cb) {
                    var perm = allPermissions.find(p => p.id === parseInt(cb.value));
                    if (perm && perm.category === cat && !cb.checked) {
                        allInCat = false;
                    }
                });
                // Toggle all
                checkboxes.forEach(function(cb) {
                    var perm = allPermissions.find(p => p.id === parseInt(cb.value));
                    if (perm && perm.category === cat) {
                        cb.checked = !allInCat;
                    }
                });
                this.textContent = allInCat ? 'Select All' : 'Deselect All';
            });
        });

        // Configure Save button
        document.getElementById('modalActionBtn').onclick = function() {
            document.getElementById('roleForm').submit();
        };

        var modal = new bootstrap.Modal(document.getElementById('genericModal'));
        modal.show();
    }

    // Add role button
    document.getElementById('addRoleBtn').addEventListener('click', function() {
        showRoleModal('Add Role', null);
    });

    // Edit role buttons – fetch role data from rolesData
    document.querySelectorAll('.edit-role-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var roleId = parseInt(this.getAttribute('data-role-id'));
            var role = rolesData.find(function(r) { return r.id === roleId; });
            if (role) {
                showRoleModal('Edit Role', role);
            } else {
                console.error('Role not found');
            }
        });
    });

    // Delete role buttons
    document.querySelectorAll('.delete-role-btn').forEach(function(btn) {
        btn.addEventListener('click', function() {
            var id = this.getAttribute('data-role-id');
            var name = this.getAttribute('data-role-name');
            document.getElementById('deleteModalBody').innerHTML =
                'Are you sure you want to delete the role <strong>' + escapeHtml(name) + '</strong>?';
            document.getElementById('deleteModalYesBtn').onclick = function() {
                var form = document.createElement('form');
                form.method = 'POST';
                form.action = '${ctx}/admin/roles/delete';
                var csrfField = document.createElement('input');
                csrfField.type = 'hidden';
                csrfField.name = '_csrf';
                csrfField.value = '${sessionScope.csrfToken}';
                form.appendChild(csrfField);
                var idField = document.createElement('input');
                idField.type = 'hidden';
                idField.name = 'id';
                idField.value = id;
                form.appendChild(idField);
                document.body.appendChild(form);
                form.submit();
            };
            var deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
            deleteModal.show();
        });
    });
</script>