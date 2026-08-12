<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Document List - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .table-hover tbody tr:hover {
            background-color: #f8f9fa;
        }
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

    <!-- Main Content -->
    <div class="container mt-4">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h2 class="mb-0"><i class="bi bi-file-earmark-text"></i> Documents</h2>
            <a href="${pageContext.request.contextPath}/document/upload" class="btn btn-primary">
                <i class="bi bi-cloud-upload"></i> Upload New Document
            </a>
        </div>

        <!-- Flash Messages -->
        <c:if test="${not empty successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="bi bi-exclamation-triangle"></i> <c:out value="${errorMessage}"/>
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <!-- Record count info -->
        <c:if test="${not empty totalDocuments and totalDocuments > 0}">
            <p class="text-muted mb-2">
                Showing <strong>${startItem}</strong>–<strong>${endItem}</strong> of <strong>${totalDocuments}</strong> documents
            </p>
        </c:if>

        <!-- Documents Table -->
        <c:choose>
            <c:when test="${empty documents}">
                <div class="alert alert-info">
                    <i class="bi bi-info-circle"></i> No documents found.
                </div>
            </c:when>
            <c:otherwise>
                <div class="table-responsive">
                    <table class="table table-bordered table-hover align-middle">
                        <caption class="visually-hidden">
                            Uploaded university documents
                        </caption>
                        <thead class="table-dark">
                            <tr>
                                <th scope="col">File Name</th>
                                <th scope="col">Description</th>
                                <th scope="col">Size</th>
                                <th scope="col">Uploaded By</th>
                                <th scope="col">Upload Date</th>
                                <th scope="col" class="text-center">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${documents}" var="doc">
                                <tr>
                                    <td><c:out value="${doc.fileName}"/></td>
                                    <td><c:out value="${doc.description}" default="—"/></td>
                                    <td><c:out value="${doc.formattedFileSize}" default="—"/></td>
                                    <td><c:out value="${doc.uploadedBy}" default="—"/></td>
                                    <td><c:out value="${doc.formattedUploadDate}" default="—"/></td>
                                    <td class="text-center">
                                        <!-- View / Download -->
                                        <a href="${pageContext.request.contextPath}/document/view/${doc.id}"
                                           class="btn btn-sm btn-outline-primary"
                                           aria-label="View document ${fn:escapeXml(doc.fileName)}"
                                           title="View">
                                            <i class="bi bi-eye"></i>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/document/download/${doc.id}"
                                           class="btn btn-sm btn-outline-success"
                                           aria-label="Download document ${fn:escapeXml(doc.fileName)}"
                                           title="Download">
                                            <i class="bi bi-download"></i>
                                        </a>
                                        <!-- Delete button – conditionally shown (server still enforces) -->
                                        <c:if test="${canDeleteDocuments}">
                                            <form action="${pageContext.request.contextPath}/document/delete" method="post"
                                                  style="display: inline;">
                                                <input type="hidden" name="id" value="${doc.id}">
                                                <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">
                                                <button type="submit" class="btn btn-sm btn-outline-danger"
                                                        aria-label="Delete document ${fn:escapeXml(doc.fileName)}"
                                                        onclick="return confirm('Are you sure you want to delete this document?')">
                                                    <i class="bi bi-trash"></i>
                                                </button>
                                            </form>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>

                <!-- Pagination (windowed) -->
                <c:if test="${totalPages > 1}">
                    <nav aria-label="Document list pagination">
                        <ul class="pagination justify-content-center">
                            <c:if test="${currentPage > 1}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage - 1}" aria-label="Previous">«</a>
                                </li>
                            </c:if>

                            <!-- Window around current page ± 2 -->
                            <c:set var="startPage" value="${currentPage - 2}"/>
                            <c:set var="endPage" value="${currentPage + 2}"/>
                            <c:if test="${startPage < 1}">
                                <c:set var="startPage" value="1"/>
                                <c:set var="endPage" value="${startPage + 4}"/>
                            </c:if>
                            <c:if test="${endPage > totalPages}">
                                <c:set var="endPage" value="${totalPages}"/>
                                <c:set var="startPage" value="${endPage - 4}"/>
                                <c:if test="${startPage < 1}">
                                    <c:set var="startPage" value="1"/>
                                </c:if>
                            </c:if>

                            <!-- First page + ellipsis -->
                            <c:if test="${startPage > 1}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=1">1</a>
                                </li>
                                <c:if test="${startPage > 2}">
                                    <li class="page-item disabled"><span class="page-link">…</span></li>
                                </c:if>
                            </c:if>

                            <c:forEach begin="${startPage}" end="${endPage}" var="i">
                                <li class="page-item ${i == currentPage ? 'active' : ''}">
                                    <a class="page-link"
                                       href="?page=${i}"
                                       <c:if test="${i == currentPage}">aria-current="page"</c:if>>
                                        ${i}
                                    </a>
                                </li>
                            </c:forEach>

                            <!-- Last page + ellipsis -->
                            <c:if test="${endPage < totalPages}">
                                <c:if test="${endPage < totalPages - 1}">
                                    <li class="page-item disabled"><span class="page-link">…</span></li>
                                </c:if>
                                <li class="page-item">
                                    <a class="page-link" href="?page=${totalPages}">${totalPages}</a>
                                </li>
                            </c:if>

                            <c:if test="${currentPage < totalPages}">
                                <li class="page-item">
                                    <a class="page-link" href="?page=${currentPage + 1}" aria-label="Next">»</a>
                                </li>
                            </c:if>
                        </ul>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>

    <!-- Footer -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <!-- Bootstrap JS (eventually move to shared layout) -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
</body>
</html>