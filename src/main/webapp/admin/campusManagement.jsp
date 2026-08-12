<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration --%>
<c:set var="currentPage" value="adminCampuses" scope="request"/>
<c:set var="pageTitle" value="Campus Management" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-building me-2" aria-hidden="true"></i><c:out value="${pageTitle}"/></h4>
        <a href="${ctx}/admin/campuses?action=add" class="btn btn-dmu">
            <i class="fas fa-plus me-1" aria-hidden="true"></i> Add Campus
        </a>
    </div>

    <%-- Server‑side messages (not param.error) --%>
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

    <!-- Campus statistics -->
    <div class="row mb-3">
        <div class="col-md-3 col-6 mb-2">
            <div class="border rounded p-2 text-center bg-light">
                <div class="small text-muted">Total</div>
                <div class="fw-bold fs-5"><c:out value="${totalCampuses}"/></div>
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
                <div class="small text-muted">Inactive</div>
                <div class="fw-bold fs-5 text-secondary"><c:out value="${inactiveCount}"/></div>
            </div>
        </div>
    </div>

    <!-- Search & Filter -->
    <div class="card mb-3">
        <div class="card-body">
            <form method="get" action="${ctx}/admin/campuses" class="row g-2 align-items-end">
                <div class="col-12 col-md-4">
                    <label class="form-label small fw-semibold">Search</label>
                    <input type="text" name="search" class="form-control" placeholder="Name, address, phone..."
                           value="<c:out value='${param.search}'/>">
                </div>
                <div class="col-12 col-md-2">
                    <label class="form-label small fw-semibold">Status</label>
                    <select name="status" class="form-select">
                        <option value="">All</option>
                        <option value="active" ${param.status == 'active' ? 'selected' : ''}>Active</option>
                        <option value="inactive" ${param.status == 'inactive' ? 'selected' : ''}>Inactive</option>
                    </select>
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <button type="submit" class="btn btn-dmu btn-sm w-100">
                        <i class="fas fa-search me-1" aria-hidden="true"></i> Search
                    </button>
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <a href="${ctx}/admin/campuses" class="btn btn-outline-secondary btn-sm w-100">
                        <i class="fas fa-times me-1" aria-hidden="true"></i> Clear
                    </a>
                </div>
            </form>
        </div>
    </div>

    <!-- Campuses Table -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <h6 class="mb-0"><i class="fas fa-list me-2" aria-hidden="true"></i>Campus List</h6>
            <small class="text-muted">
                <c:choose>
                    <c:when test="${not empty totalCampuses}">
                        Total: <c:out value="${totalCampuses}"/> campuses
                    </c:when>
                    <c:otherwise>0 campuses</c:otherwise>
                </c:choose>
            </small>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-striped table-hover mb-0">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Address</th>
                            <th>Phone</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:if test="${not empty campuses}">
                            <c:forEach var="campus" items="${campuses}">
                                <tr>
                                    <td><c:out value="${campus.id}"/></td>
                                    <td><strong><c:out value="${campus.name}"/></strong></td>
                                    <td><c:out value="${campus.address}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty campus.phone}">
                                                <c:out value="${campus.phone}"/>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">—</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <span class="badge ${campus.active ? 'bg-success' : 'bg-secondary'}">
                                            ${campus.active ? 'Active' : 'Inactive'}
                                        </span>
                                    </td>
                                    <td>
                                        <div class="btn-group btn-group-sm">
                                            <a href="${ctx}/admin/campuses?action=edit&id=${campus.id}"
                                               class="btn btn-outline-primary" title="Edit campus"
                                               aria-label="Edit campus">
                                                <i class="fas fa-edit" aria-hidden="true"></i>
                                            </a>
                                            <%-- Safe delete button – no inline campus name in onclick --%>
                                            <button type="button" class="btn btn-outline-danger"
                                                    data-campus-id="${campus.id}"
                                                    data-campus-name="<c:out value='${campus.name}'/>"
                                                    title="Delete campus"
                                                    aria-label="Delete campus">
                                                <i class="fas fa-trash-alt" aria-hidden="true"></i>
                                            </button>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty campuses}">
                            <tr>
                                <td colspan="6" class="text-center py-4">
                                    <i class="fas fa-building fa-2x mb-2 text-muted" aria-hidden="true"></i>
                                    <p class="text-muted mb-0">
                                        <c:choose>
                                            <c:when test="${not empty param.search or not empty param.status}">
                                                No campuses match your search.
                                            </c:when>
                                            <c:otherwise>
                                                No campuses have been created yet.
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
                <nav aria-label="Campus pagination">
                    <ul class="pagination mb-0">
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage <= 1}">
                                    <span class="page-link" aria-disabled="true">« First</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/campuses'>
                                        <c:param name='page' value='1'/>
                                        <c:param name='search' value='${param.search}'/>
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
                                    <a class="page-link" href="<c:url value='/admin/campuses'>
                                        <c:param name='page' value='${currentPage - 1}'/>
                                        <c:param name='search' value='${param.search}'/>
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
                                <a class="page-link" href="<c:url value='/admin/campuses'>
                                    <c:param name='page' value='${i}'/>
                                    <c:param name='search' value='${param.search}'/>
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
                                    <a class="page-link" href="<c:url value='/admin/campuses'>
                                        <c:param name='page' value='${currentPage + 1}'/>
                                        <c:param name='search' value='${param.search}'/>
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
                                    <a class="page-link" href="<c:url value='/admin/campuses'>
                                        <c:param name='page' value='${totalPages}'/>
                                        <c:param name='search' value='${param.search}'/>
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

<%-- Include reusable modals (delete confirmation) --%>
<jsp:include page="/WEB-INF/includes/modals.jsp"/>

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<script>
    // Attach delete confirmation without inline campus names
    document.addEventListener('DOMContentLoaded', function () {
        var deleteButtons = document.querySelectorAll('[data-campus-id]');
        deleteButtons.forEach(function (btn) {
            btn.addEventListener('click', function () {
                var campusId = this.getAttribute('data-campus-id');
                var campusName = this.getAttribute('data-campus-name');
                // Set modal body text safely
                document.getElementById('deleteModalBody').innerHTML =
                    'Are you sure you want to delete <strong>' + escapeHtml(campusName) + '</strong>? This action cannot be undone.';
                // Configure the confirm button to perform a POST request
                document.getElementById('deleteModalYesBtn').onclick = function () {
                    var form = document.createElement('form');
                    form.method = 'POST';
                    form.action = '${ctx}/admin/campuses/delete';
                    var csrfField = document.createElement('input');
                    csrfField.type = 'hidden';
                    csrfField.name = '_csrf';
                    csrfField.value = '${sessionScope.csrfToken}';
                    form.appendChild(csrfField);
                    var idField = document.createElement('input');
                    idField.type = 'hidden';
                    idField.name = 'id';
                    idField.value = campusId;
                    form.appendChild(idField);
                    document.body.appendChild(form);
                    form.submit();
                };
                var deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
                deleteModal.show();
            });
        });
    });

    function escapeHtml(text) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(text));
        return div.innerHTML;
    }
</script>