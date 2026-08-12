<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Upload Photo - University Student Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-9ndCyUaIbzAi2FUVXJi0CjmCapSmO7SnpJef0486qhLnuZ2cdeRhO02iuK6FUUVM" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css">
    <style>
        .form-container { max-width: 600px; margin: 30px auto; }
        .drop-zone {
            border: 2px dashed #ccc;
            border-radius: 10px;
            padding: 30px;
            text-align: center;
            transition: background-color 0.3s, border-color 0.3s;
            cursor: pointer;
            background: none;
            width: 100%;
            color: inherit;
            font: inherit;
        }
        .drop-zone.dragover {
            background-color: #f0f8ff;
            border-color: #0d6efd;
        }
        .preview-img {
            max-width: 200px;
            max-height: 200px;
            margin-top: 10px;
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
                        <a class="nav-link" href="${pageContext.request.contextPath}/profile">
                            <i class="bi bi-arrow-left" aria-hidden="true"></i> Back to Profile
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
            <div class="card-header bg-primary text-white">
                <h4 class="mb-0"><i class="bi bi-camera" aria-hidden="true"></i> Upload Profile Photo</h4>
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

                <form action="${pageContext.request.contextPath}/student/upload-photo" method="post"
                      enctype="multipart/form-data" id="uploadForm" novalidate>
                    <!-- CSRF Token -->
                    <input type="hidden" name="_csrf" value="${fn:escapeXml(csrfToken)}">

                    <!-- Drop Zone (now a button for keyboard accessibility) -->
                    <div class="mb-3">
                        <label class="form-label">Choose a Photo</label>
                        <button type="button" id="dropZone" class="drop-zone" tabindex="0" role="button"
                                aria-label="Drop photo here or click to browse. Accepts JPEG or PNG up to 2 MB.">
                            <i class="bi bi-cloud-upload" style="font-size: 2rem;" aria-hidden="true"></i>
                            <p class="mt-2 mb-1">Drag &amp; drop a photo here, or click to browse</p>
                            <small class="text-muted">JPEG, PNG (max 2 MB)</small>
                            <input type="file" id="fileInput" name="photo" class="d-none"
                                   accept="image/jpeg,image/png,.jpg,.jpeg,.png">
                        </button>
                        <div id="fileInfo" class="mt-2 d-none">
                            <p class="mb-1"><strong id="fileNameDisplay"></strong> (<span id="fileSizeDisplay"></span>)</p>
                            <img id="imagePreview" class="preview-img d-block" src="#" alt="Preview of selected photo">
                        </div>
                        <div id="fileFeedback" class="invalid-feedback"></div>
                    </div>

                    <!-- Buttons -->
                    <div class="d-flex justify-content-end gap-2">
                        <a href="${pageContext.request.contextPath}/profile" class="btn btn-secondary">
                            Cancel
                        </a>
                        <button type="submit" class="btn btn-primary" id="submitBtn">
                            <i class="bi bi-cloud-upload" aria-hidden="true"></i> Upload Photo
                        </button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <footer class="bg-dark text-white text-center py-3 mt-5">
        <p class="mb-0">&copy; 2026 University Student Management System. All rights reserved.</p>
    </footer>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"
            integrity="sha384-geWF76RCwLtnZ8qwWowPQNguL3RmwHVBC9FhGdlKrxdiJJigb/j/68SIy3Te4Bkz"
            crossorigin="anonymous"></script>
    <script>
        (function() {
            const dropZone = document.getElementById('dropZone');
            const fileInput = document.getElementById('fileInput');
            const fileInfo = document.getElementById('fileInfo');
            const fileNameDisplay = document.getElementById('fileNameDisplay');
            const fileSizeDisplay = document.getElementById('fileSizeDisplay');
            const imagePreview = document.getElementById('imagePreview');
            const fileFeedback = document.getElementById('fileFeedback');
            const submitBtn = document.getElementById('submitBtn');
            const form = document.getElementById('uploadForm');

            const MAX_SIZE_MB = 2;
            const MAX_SIZE_BYTES = MAX_SIZE_MB * 1024 * 1024;
            const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/jpg'];
            const MAX_WIDTH = 2000;
            const MAX_HEIGHT = 2000;

            // Clear any previous preview
            function clearPreview() {
                imagePreview.removeAttribute('src');
                fileInfo.classList.add('d-none');
                fileInput.value = '';
            }

            function showError(message) {
                fileFeedback.textContent = message;
                fileFeedback.style.display = 'block';
                fileInput.classList.add('is-invalid');
            }

            function clearError() {
                fileFeedback.textContent = '';
                fileFeedback.style.display = 'none';
                fileInput.classList.remove('is-invalid');
            }

            function formatFileSize(bytes) {
                if (bytes < 1024) return bytes + ' B';
                const kb = bytes / 1024;
                if (kb < 1024) return kb.toFixed(1) + ' KB';
                const mb = kb / 1024;
                return mb.toFixed(1) + ' MB';
            }

            function handleFile(file) {
                clearError();
                clearPreview();
                if (!file) return;

                // Validate type
                if (!ALLOWED_TYPES.includes(file.type)) {
                    showError('Invalid file type. Only JPEG and PNG images are allowed.');
                    return;
                }

                // Validate size
                if (file.size > MAX_SIZE_BYTES) {
                    showError('File size exceeds ' + MAX_SIZE_MB + ' MB. Please choose a smaller file.');
                    return;
                }

                // Display filename and size
                fileNameDisplay.textContent = file.name;
                fileSizeDisplay.textContent = formatFileSize(file.size);
                fileInfo.classList.remove('d-none');

                // Read file for preview and dimension check
                const reader = new FileReader();
                reader.onerror = function() {
                    showError('Unable to preview this image. Please select another file.');
                    clearPreview();
                };
                reader.onload = function(e) {
                    const img = new Image();
                    img.onerror = function() {
                        showError('The selected file is not a valid image.');
                        clearPreview();
                    };
                    img.onload = function() {
                        // Check dimensions before displaying preview
                        if (img.width > MAX_WIDTH || img.height > MAX_HEIGHT) {
                            showError('Image dimensions are too large (max ' + MAX_WIDTH + 'x' + MAX_HEIGHT + ' px).');
                            clearPreview();
                            return;
                        }
                        imagePreview.src = e.target.result;
                    };
                    img.src = e.target.result;
                };
                reader.readAsDataURL(file);
            }

            // Click to browse
            dropZone.addEventListener('click', () => fileInput.click());

            // Keyboard accessibility
            dropZone.addEventListener('keydown', function(e) {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    fileInput.click();
                }
            });

            // Drag & drop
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

            // Prevent double submission
            form.addEventListener('submit', function(e) {
                if (!fileInput.files.length) {
                    e.preventDefault();
                    showError('Please select a photo to upload.');
                    return;
                }
                if (fileInput.classList.contains('is-invalid')) {
                    e.preventDefault();
                    return;
                }
                submitBtn.disabled = true;
                submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Uploading...';
            });
        })();
    </script>
</body>
</html>