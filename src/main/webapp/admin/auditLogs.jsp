<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<%-- Page configuration (breadcrumb, title set by servlet) --%>
<c:set var="currentPage" value="adminAudit" scope="request"/>
<c:set var="pageTitle" value="Audit Logs" scope="request"/>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<jsp:include page="/WEB-INF/includes/header.jsp"/>

<div class="container-fluid p-3 p-md-4">

    <div class="d-flex justify-content-between align-items-center mb-4">
        <h4><i class="fas fa-history me-2"></i><c:out value="${pageTitle}"/></h4>
        <div>
            <button class="btn btn-outline-dmu btn-sm" onclick="window.location.reload()" title="Refresh">
                <i class="fas fa-sync-alt"></i>
            </button>
        </div>
    </div>

    <!-- Filter Bar -->
    <div class="card mb-3">
        <div class="card-body">
            <form method="get" action="${ctx}/admin/auditLogs" class="row g-2 align-items-end" id="filterForm">
                <div class="col-12 col-md-3">
                    <label class="form-label small fw-semibold">User ID</label>
                    <input type="number" name="userId" class="form-control" placeholder="User ID"
                           value="<c:out value='${param.userId}'/>">
                </div>
                <div class="col-12 col-md-3">
                    <label class="form-label small fw-semibold">Action</label>
                    <select name="action" class="form-select">
                        <option value="">All Actions</option>
                        <option value="LOGIN" ${param.action == 'LOGIN' ? 'selected' : ''}>Login</option>
                        <option value="LOGOUT" ${param.action == 'LOGOUT' ? 'selected' : ''}>Logout</option>
                        <option value="CREATE_STUDENT" ${param.action == 'CREATE_STUDENT' ? 'selected' : ''}>Create Student</option>
                        <option value="UPDATE_STUDENT" ${param.action == 'UPDATE_STUDENT' ? 'selected' : ''}>Update Student</option>
                        <option value="DELETE_STUDENT" ${param.action == 'DELETE_STUDENT' ? 'selected' : ''}>Delete Student</option>
                        <option value="ENROLL" ${param.action == 'ENROLL' ? 'selected' : ''}>Enrollment</option>
                        <option value="DROP" ${param.action == 'DROP' ? 'selected' : ''}>Drop Course</option>
                        <option value="GRADE_ENTRY" ${param.action == 'GRADE_ENTRY' ? 'selected' : ''}>Grade Entry</option>
                        <option value="ACCESS_ALLOWED" ${param.action == 'ACCESS_ALLOWED' ? 'selected' : ''}>Access Allowed</option>
                        <option value="ACCESS_DENIED" ${param.action == 'ACCESS_DENIED' ? 'selected' : ''}>Access Denied</option>
                    </select>
                </div>
                <div class="col-12 col-md-2">
                    <label class="form-label small fw-semibold">Start Date</label>
                    <input type="date" name="startDate" class="form-control"
                           value="<c:out value='${param.startDate}'/>">
                </div>
                <div class="col-12 col-md-2">
                    <label class="form-label small fw-semibold">End Date</label>
                    <input type="date" name="endDate" class="form-control"
                           value="<c:out value='${param.endDate}'/>">
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <button type="submit" class="btn btn-dmu btn-sm w-100">
                        <i class="fas fa-filter me-1"></i> Apply
                    </button>
                </div>
                <div class="col-12 col-md-2 d-flex align-items-end">
                    <a href="${ctx}/admin/auditLogs" class="btn btn-outline-secondary btn-sm w-100">
                        <i class="fas fa-times me-1"></i> Clear
                    </a>
                </div>
            </form>
        </div>
    </div>

    <!-- Export & Info Bar -->
    <div class="d-flex justify-content-end mb-2">
        <div class="btn-group">
            <a href="${ctx}/admin/auditLogs?export=csv&<c:out value='${pageContext.request.queryString}'/>" class="btn btn-sm btn-outline-secondary">
                <i class="fas fa-file-csv me-1"></i> CSV
            </a>
            <a href="${ctx}/admin/auditLogs?export=pdf&<c:out value='${pageContext.request.queryString}'/>" class="btn btn-sm btn-outline-secondary">
                <i class="fas fa-file-pdf me-1"></i> PDF
            </a>
        </div>
    </div>

    <!-- Audit Logs Table -->
    <div class="card">
        <div class="card-header d-flex justify-content-between align-items-center">
            <h6 class="mb-0"><i class="fas fa-list me-2"></i>Audit Entries</h6>
            <small class="text-muted">
                <c:choose>
                    <c:when test="${not empty totalLogs}">
                        Total: <c:out value="${totalLogs}"/> entries
                    </c:when>
                    <c:otherwise>0 entries</c:otherwise>
                </c:choose>
            </small>
        </div>
        <div class="card-body p-0">
            <div class="table-responsive">
                <table class="table table-striped table-hover mb-0">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Timestamp</th>
                            <th>User</th>
                            <th>Action</th>
                            <th>Table / Record</th>
                            <th>IP Address</th>
                            <th>Details</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:if test="${not empty auditLogs}">
                            <c:forEach var="log" items="${auditLogs}">
                                <tr>
                                    <td><c:out value="${log.id}"/></td>
                                    <td><c:out value="${log.timestamp}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty log.userId}">
                                                <span class="badge bg-secondary"><c:out value="${log.userId}"/></span>
                                            </c:when>
                                            <c:otherwise><span class="text-muted">—</span></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:set var="badge" value="bg-primary"/>
                                        <c:choose>
                                            <c:when test="${fn:containsIgnoreCase(log.action, 'DELETE')}"><c:set var="badge" value="bg-danger"/></c:when>
                                            <c:when test="${fn:containsIgnoreCase(log.action, 'LOGIN') or fn:containsIgnoreCase(log.action, 'LOGOUT')}"><c:set var="badge" value="bg-info text-dark"/></c:when>
                                            <c:when test="${fn:containsIgnoreCase(log.action, 'DENIED') or fn:containsIgnoreCase(log.action, 'FAIL')}"><c:set var="badge" value="bg-warning text-dark"/></c:when>
                                        </c:choose>
                                        <span class="badge ${badge}"><c:out value="${log.action}"/></span>
                                    </td>
                                    <td>
                                        <small><c:out value="${log.tableName}"/><c:if test="${not empty log.recordId}"> #<c:out value="${log.recordId}"/></c:if></small>
                                    </td>
                                    <td><code><c:out value="${log.ipAddress}"/></code></td>
                                    <td>
                                        <button type="button" class="btn btn-sm btn-outline-secondary detail-btn"
                                                data-bs-toggle="popover" data-bs-trigger="focus" tabindex="0"
                                                data-old="<c:out value='${log.oldValue}'/>"
                                                data-new="<c:out value='${log.newValue}'/>"
                                                title="Audit Details">
                                            <i class="fas fa-search"></i>
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:if>
                        <c:if test="${empty auditLogs}">
                            <tr>
                                <td colspan="7" class="text-center py-4">
                                    <i class="fas fa-inbox fa-2x mb-2 text-muted"></i>
                                    <p class="text-muted mb-0">No audit logs found</p>
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <!-- Pagination (windowed) -->
        <c:if test="${totalPages > 1}">
            <div class="card-footer d-flex justify-content-between align-items-center flex-wrap">
                <div class="mb-2 mb-md-0">
                    Page <c:out value="${currentPage}"/> of <c:out value="${totalPages}"/>
                </div>
                <nav aria-label="Audit log pagination">
                    <ul class="pagination mb-0">
                        <!-- First & Previous -->
                        <li class="page-item ${currentPage <= 1 ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage <= 1}">
                                    <span class="page-link" aria-disabled="true">« First</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/auditLogs'>
                                        <c:param name='page' value='1'/>
                                        <c:param name='userId' value='${param.userId}'/>
                                        <c:param name='action' value='${param.action}'/>
                                        <c:param name='startDate' value='${param.startDate}'/>
                                        <c:param name='endDate' value='${param.endDate}'/>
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
                                    <a class="page-link" href="<c:url value='/admin/auditLogs'>
                                        <c:param name='page' value='${currentPage - 1}'/>
                                        <c:param name='userId' value='${param.userId}'/>
                                        <c:param name='action' value='${param.action}'/>
                                        <c:param name='startDate' value='${param.startDate}'/>
                                        <c:param name='endDate' value='${param.endDate}'/>
                                    </c:url>">‹ Prev</a>
                                </c:otherwise>
                            </c:choose>
                        </li>

                        <!-- Page number window (max 5 around current) -->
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
                                <a class="page-link" href="<c:url value='/admin/auditLogs'>
                                    <c:param name='page' value='${i}'/>
                                    <c:param name='userId' value='${param.userId}'/>
                                    <c:param name='action' value='${param.action}'/>
                                    <c:param name='startDate' value='${param.startDate}'/>
                                    <c:param name='endDate' value='${param.endDate}'/>
                                </c:url>"><c:out value="${i}"/></a>
                            </li>
                        </c:forEach>

                        <c:if test="${endPage < totalPages}">
                            <li class="page-item disabled"><span class="page-link">…</span></li>
                        </c:if>

                        <!-- Next & Last -->
                        <li class="page-item ${currentPage >= totalPages ? 'disabled' : ''}">
                            <c:choose>
                                <c:when test="${currentPage >= totalPages}">
                                    <span class="page-link" aria-disabled="true">Next ›</span>
                                </c:when>
                                <c:otherwise>
                                    <a class="page-link" href="<c:url value='/admin/auditLogs'>
                                        <c:param name='page' value='${currentPage + 1}'/>
                                        <c:param name='userId' value='${param.userId}'/>
                                        <c:param name='action' value='${param.action}'/>
                                        <c:param name='startDate' value='${param.startDate}'/>
                                        <c:param name='endDate' value='${param.endDate}'/>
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
                                    <a class="page-link" href="<c:url value='/admin/auditLogs'>
                                        <c:param name='page' value='${totalPages}'/>
                                        <c:param name='userId' value='${param.userId}'/>
                                        <c:param name='action' value='${param.action}'/>
                                        <c:param name='startDate' value='${param.startDate}'/>
                                        <c:param name='endDate' value='${param.endDate}'/>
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

<jsp:include page="/WEB-INF/includes/footer.jsp"/>

<!-- Popover initialization (non‑inline, could be moved to main.js) -->
<script>
    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('.detail-btn').forEach(function (btn) {
            var oldVal = btn.getAttribute('data-old') || '';
            var newVal = btn.getAttribute('data-new') || '';
            var content = '<strong>Old:</strong> ' + escapeHtml(oldVal) + '<br><strong>New:</strong> ' + escapeHtml(newVal);
            btn.setAttribute('data-bs-content', content);
            btn.setAttribute('data-bs-html', 'true');   // we are safe because we escape the values
            new bootstrap.Popover(btn, {
                trigger: 'focus',
                html: true
            });
        });
    });

    function escapeHtml(text) {
        var div = document.createElement('div');
        div.appendChild(document.createTextNode(text));
        return div.innerHTML;
    }
</script>