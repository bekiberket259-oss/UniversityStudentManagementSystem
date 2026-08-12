<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Upload Document - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container {
            max-width: 700px;
            margin: 30px auto;
        }
        .required:after {
            content: " *";
            color: red;
        }
        .char-counter {
            font-size: 0.875rem;
            color: #6c757d;
            text-align: right;
        }
        .drop-zone {
            border: 2px dashed #ccc;
            border-radius: 10px;
            padding: 30px;
            text-align: center;
            transition: background-color 0.3s, border-color 0.3s;
            cursor: pointer;
        }
        .drop-zone.dragover {
            background-color: #f0f8ff;
            border-color: #0d6efd;
        }
        .preview-area img {
            max-width: 100px;
            margin-top: 10px;
        }
        #uploadProgress {
            height: 20px;
        }
        .autocomplete-results {
            position: absolute;
            z-index: 1000;
            max-height: 200px;
            overflow-y: auto;
            border: 1px solid #ced4da;
            border-radius: 0 0 5px 5px;
            background-color: #fff;
            width: 100%;
        }
        .autocomplete-results .list-group-item {
            cursor: pointer;
        }
        .autocomplete-results .list-group-item:hover {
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/document/list">
                            <i class="bi bi-arrow-left"></i> Back to Documents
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

    <!-- Main Content -->
    <div class="container form-container">
        <div class="card shadow">
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0"><i class="bi bi-cloud-upload"></i> Upload New Document</h4>
            </div>
            <div class="card-body">
                <!-- Flash Messages (for normal redirects) -->
                <c:if test="${not empty successMessage}">
                    <div class="alert alert-success alert-dismissible fade show" role="alert">
                        <i class="bi bi-check-circle"></i> <c:out value="${successMessage}"/>
                        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
                    </div>
                </c:if>
                <div id="globalError" class="alert alert-danger d-none" role="alert"></div>

                <!-- Configurable limits (server should set these attributes) -->
                <c:set var="maxFileSizeMb" value="${not empty maxFileSizeMb ? maxFileSizeMb : 10}"/>
                <c:set var="allowedExtensions" value="${not empty allowedExtensions ? allowedExtensions : 'pdf,jpg,jpeg,png,doc,docx'}"/>
                <c:set var="maxDescriptionLength" value="500"/>

                <form action="${pageContext.request.contextPath}/document/upload" method="post"
                      enctype="multipart/form-data" id="uploadForm" novalidate>
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                    <!-- Drop Zone & File Selection -->
                    <div class="mb-3">
                        <label class="form-label required">Document File</label>
                        <div id="dropZone" class="drop-zone" aria-label="Drop file here or click to browse">
                            <i class="bi bi-cloud-upload" style="font-size: 2rem;"></i>
                            <p class="mt-2 mb-1">Drag &amp; drop a file here, or click to browse</p>
                            <small class="text-muted">Allowed: ${allowedExtensions} (Max ${maxFileSizeMb} MB)</small>
                            <input type="file" id="fileInput" name="file" class="d-none"
                                   accept="${fn:replace(allowedExtensions, ',', ',.')}">
                        </div>
                        <!-- Selected file info -->
                        <div id="fileInfo" class="mt-2 d-none">
                            <div class="d-flex align-items-center">
                                <i id="fileIcon" class="bi bi-file-earmark me-2 fs-4"></i>
                                <div>
                                    <strong id="fileNameDisplay"></strong>
                                    <small class="text-muted d-block" id="fileSizeDisplay"></small>
                                </div>
                            </div>
                            <div id="imagePreview" class="preview-area"></div>
                        </div>
                        <div id="fileFeedback" class="invalid-feedback"></div>
                    </div>

                    <!-- Student Association with Searchable Autocomplete -->
                    <div class="mb-3">
                        <label for="studentSearch" class="form-label">Associate with Student</label>
                        <div class="position-relative">
                            <input type="text" id="studentSearch" class="form-control"
                                   placeholder="Search student by name or ID" autocomplete="off"
                                   aria-describedby="studentHelp">
                            <input type="hidden" id="studentId" name="studentId" value="${param.studentId}">
                            <div id="studentResults" class="autocomplete-results list-group d-none"></div>
                        </div>
                        <div id="studentFeedback" class="invalid-feedback"></div>
                        <small id="studentHelp" class="form-text text-muted">Start typing to search for a student (optional).</small>
                    </div>

                    <!-- Description -->
                    <div class="mb-3">
                        <label for="description" class="form-label">Description</label>
                        <textarea class="form-control" id="description" name="description" rows="3"
                                  maxlength="${maxDescriptionLength}" placeholder="Optional description"
                                  aria-describedby="descCounter"><c:out value="${param.description}"/></textarea>
                        <div id="descCounter" class="char-counter">
                            <span id="descCount">0</span>/${maxDescriptionLength}
                        </div>
                        <div id="descriptionFeedback" class="invalid-feedback"></div>
                    </div>

                    <!-- Upload Progress Bar -->
                    <div id="progressArea" class="mb-3 d-none">
                        <div class="d-flex justify-content-between">
                            <span id="progressLabel">Uploading...</span>
                            <span id="progressPercent">0%</span>
                        </div>
                        <div class="progress" id="uploadProgress">
                            <div class="progress-bar progress-bar-striped progress-bar-animated" 
                                 role="progressbar" aria-valuenow="0" aria-valuemin="0" aria-valuemax="100" style="width: 0%"></div>
                        </div>
                    </div>

                    <div class="d-grid gap-2 d-md-flex justify-content-md-end">
                        <a href="${pageContext.request.contextPath}/document/list" class="btn btn-secondary me-md-2">
                            <i class="bi bi-x-circle"></i> Cancel
                        </a>
                        <button type="submit" class="btn btn-primary" id="submitBtn">
                            <i class="bi bi-cloud-upload"></i> Upload Document
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <!-- Footer -->
    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
    <script>
        (function() {
            // ---------- Configuration from JSP ----------
            const MAX_SIZE_MB = ${maxFileSizeMb};
            const MAX_SIZE_BYTES = MAX_SIZE_MB * 1024 * 1024;
            const ALLOWED_EXTENSIONS = '${allowedExtensions}'.split(',').map(e => e.trim().toLowerCase());
            const CSRF_TOKEN = '${fn:escapeXml(csrfToken)}';

            // ---------- DOM Elements ----------
            const dropZone = document.getElementById('dropZone');
            const fileInput = document.getElementById('fileInput');
            const fileInfo = document.getElementById('fileInfo');
            const fileNameDisplay = document.getElementById('fileNameDisplay');
            const fileSizeDisplay = document.getElementById('fileSizeDisplay');
            const fileIcon = document.getElementById('fileIcon');
            const imagePreview = document.getElementById('imagePreview');
            const fileFeedback = document.getElementById('fileFeedback');

            const studentSearch = document.getElementById('studentSearch');
            const studentIdHidden = document.getElementById('studentId');
            const studentResults = document.getElementById('studentResults');
            const studentFeedback = document.getElementById('studentFeedback');

            const descTextarea = document.getElementById('description');
            const descCount = document.getElementById('descCount');
            const descFeedback = document.getElementById('descriptionFeedback');

            const progressArea = document.getElementById('progressArea');
            const progressBar = document.querySelector('#uploadProgress .progress-bar');
            const progressPercent = document.getElementById('progressPercent');
            const submitBtn = document.getElementById('submitBtn');
            const globalError = document.getElementById('globalError');

            const MAX_DESC_LENGTH = ${maxDescriptionLength};

            // ---------- Helper functions ----------
            function formatFileSize(bytes) {
                if (bytes < 1024) return bytes + ' B';
                const kb = bytes / 1024;
                if (kb < 1024) return kb.toFixed(1) + ' KB';
                const mb = kb / 1024;
                return mb.toFixed(1) + ' MB';
            }

            function showFieldError(fieldId, message) {
                const el = document.getElementById(fieldId);
                if (el) {
                    el.classList.add('is-invalid');
                    el.textContent = message;
                }
            }

            function clearFieldError(fieldId) {
                const el = document.getElementById(fieldId);
                if (el) {
                    el.classList.remove('is-invalid');
                    el.textContent = '';
                }
            }

            function showGlobalError(message) {
                globalError.textContent = message;
                globalError.classList.remove('d-none');
            }

            function hideGlobalError() {
                globalError.classList.add('d-none');
            }

            // ---------- File handling ----------
            function handleFile(file) {
                if (!file) {
                    fileInfo.classList.add('d-none');
                    return;
                }

                const ext = file.name.split('.').pop().toLowerCase();
                if (!ALLOWED_EXTENSIONS.includes(ext)) {
                    fileInput.value = '';
                    fileInfo.classList.add('d-none');
                    showFieldError('fileFeedback', 'Invalid file type. Allowed: ' + ALLOWED_EXTENSIONS.join(', '));
                    return;
                }

                if (file.size > MAX_SIZE_BYTES) {
                    fileInput.value = '';
                    fileInfo.classList.add('d-none');
                    showFieldError('fileFeedback', 'File size exceeds ' + MAX_SIZE_MB + ' MB limit.');
                    return;
                }

                clearFieldError('fileFeedback');
                fileNameDisplay.textContent = file.name;
                fileSizeDisplay.textContent = formatFileSize(file.size);
                fileInfo.classList.remove('d-none');

                // Image preview
                imagePreview.innerHTML = '';
                if (['jpg', 'jpeg', 'png'].includes(ext)) {
                    const reader = new FileReader();
                    reader.onload = function(e) {
                        const img = document.createElement('img');
                        img.src = e.target.result;
                        img.alt = 'Preview';
                        imagePreview.appendChild(img);
                    };
                    reader.readAsDataURL(file);
                }
            }

            dropZone.addEventListener('click', () => fileInput.click());
            dropZone.addEventListener('dragover', (e) => {
                e.preventDefault();
                dropZone.classList.add('dragover');
            });
            dropZone.addEventListener('dragleave', () => dropZone.classList.remove('dragover'));
            dropZone.addEventListener('drop', (e) => {
                e.preventDefault();
                dropZone.classList.remove('dragover');
                const files = e.dataTransfer.files;
                if (files.length) {
                    fileInput.files = files;
                    handleFile(files[0]);
                }
            });
            fileInput.addEventListener('change', () => {
                handleFile(fileInput.files[0]);
            });

            // ---------- Description counter ----------
            function updateCharCount() {
                descCount.textContent = descTextarea.value.length;
            }
            descTextarea.addEventListener('input', updateCharCount);
            updateCharCount();

            // ---------- Student search autocomplete ----------
            let searchTimeout;
            studentSearch.addEventListener('input', function() {
                const query = this.value.trim();
                clearTimeout(searchTimeout);
                if (query.length < 2) {
                    studentResults.classList.add('d-none');
                    return;
                }
                searchTimeout = setTimeout(() => {
                    fetch('${pageContext.request.contextPath}/student/search?q=' + encodeURIComponent(query))
                        .then(response => response.json())
                        .then(data => {
                            studentResults.innerHTML = '';
                            if (data.length === 0) {
                                studentResults.innerHTML = '<div class="list-group-item text-muted">No students found</div>';
                            } else {
                                data.forEach(s => {
                                    const item = document.createElement('button');
                                    item.type = 'button';
                                    item.className = 'list-group-item list-group-item-action';
                                    item.textContent = s.fullName + ' (' + s.studentId + ')';
                                    item.addEventListener('click', function() {
                                        studentSearch.value = s.fullName + ' (' + s.studentId + ')';
                                        studentIdHidden.value = s.id;
                                        studentResults.classList.add('d-none');
                                        clearFieldError('studentFeedback');
                                    });
                                    studentResults.appendChild(item);
                                });
                            }
                            studentResults.classList.remove('d-none');
                        })
                        .catch(() => {
                            studentResults.innerHTML = '<div class="list-group-item text-danger">Search failed</div>';
                            studentResults.classList.remove('d-none');
                        });
                }, 300);
            });

            // Hide results when clicking outside
            document.addEventListener('click', function(e) {
                if (!studentSearch.contains(e.target) && !studentResults.contains(e.target)) {
                    studentResults.classList.add('d-none');
                }
            });

            // ---------- Form submission with AJAX and progress ----------
            const form = document.getElementById('uploadForm');
            form.addEventListener('submit', function(e) {
                e.preventDefault();

                // Basic client validation
                hideGlobalError();
                clearFieldError('fileFeedback');
                clearFieldError('studentFeedback');
                clearFieldError('descriptionFeedback');

                const file = fileInput.files[0];
                if (!file) {
                    showFieldError('fileFeedback', 'Please select a file.');
                    return;
                }

                // Description length
                if (descTextarea.value.length > MAX_DESC_LENGTH) {
                    showFieldError('descriptionFeedback', 'Description must be at most ' + MAX_DESC_LENGTH + ' characters.');
                    return;
                }

                // Disable button, show progress
                submitBtn.disabled = true;
                progressArea.classList.remove('d-none');
                progressBar.style.width = '0%';
                progressPercent.textContent = '0%';

                const formData = new FormData();
                formData.append('_csrf', CSRF_TOKEN);
                formData.append('file', file);
                formData.append('description', descTextarea.value);
                formData.append('studentId', studentIdHidden.value);

                const xhr = new XMLHttpRequest();
                xhr.open('POST', form.action, true);
                xhr.setRequestHeader('X-Requested-With', 'XMLHttpRequest');

                xhr.upload.addEventListener('progress', function(e) {
                    if (e.lengthComputable) {
                        const percent = Math.round((e.loaded / e.total) * 100);
                        progressBar.style.width = percent + '%';
                        progressBar.setAttribute('aria-valuenow', percent);
                        progressPercent.textContent = percent + '%';
                    }
                });

                xhr.addEventListener('load', function() {
                    if (xhr.status >= 200 && xhr.status < 300) {
                        try {
                            const resp = JSON.parse(xhr.responseText);
                            if (resp.success) {
                                // Redirect to document list or display success
                                window.location.href = resp.redirectUrl || '${pageContext.request.contextPath}/document/list';
                            } else {
                                // Display errors
                                if (resp.errors) {
                                    for (const [field, msg] of Object.entries(resp.errors)) {
                                        if (field === 'file') showFieldError('fileFeedback', msg);
                                        else if (field === 'studentId') showFieldError('studentFeedback', msg);
                                        else if (field === 'description') showFieldError('descriptionFeedback', msg);
                                    }
                                }
                                if (resp.message) showGlobalError(resp.message);
                                progressArea.classList.add('d-none');
                                submitBtn.disabled = false;
                                submitBtn.innerHTML = '<i class="bi bi-cloud-upload"></i> Upload Document';
                            }
                        } catch (e) {
                            showGlobalError('Unexpected server response.');
                            progressArea.classList.add('d-none');
                            submitBtn.disabled = false;
                        }
                    } else {
                        showGlobalError('Upload failed (HTTP ' + xhr.status + ').');
                        progressArea.classList.add('d-none');
                        submitBtn.disabled = false;
                    }
                });

                xhr.addEventListener('error', function() {
                    showGlobalError('Network error during upload.');
                    progressArea.classList.add('d-none');
                    submitBtn.disabled = false;
                });

                xhr.send(formData);
            });

            // Fallback: if JavaScript is disabled, the form submits normally (progress won't show)
        })();
    </script>
</body>
</html>