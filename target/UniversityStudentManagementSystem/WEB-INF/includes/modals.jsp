<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request"/>

<%-- ==========================================================================
   DMU Student Portal – Reusable Modals
   ==========================================================================
   Include this file at the bottom of your JSP pages (or inside footer.jsp)
   to make the following modals available to JavaScript:

   - #genericModal       … for dynamic content / forms
   - #confirmModal       … for generic confirmations
   - #deleteModal        … for dangerous delete actions

   Usage (via JavaScript):
     // Set title and body then show
     var modal = new bootstrap.Modal(document.getElementById('genericModal'));
     document.getElementById('modalLabel').textContent = 'Edit Student';
     document.getElementById('modalBody').innerHTML = '<p>Loading…</p>';
     modal.show();
--%>

<!-- ==================================================================== -->
<!--  GENERIC MODAL (dynamic content, form in modal, etc.)                -->
<!-- ==================================================================== -->
<div class="modal fade" id="genericModal" tabindex="-1" aria-labelledby="modalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered modal-dialog-scrollable">
        <div class="modal-content">
            <div class="modal-header bg-dmu-blue text-white">
                <h5 class="modal-title" id="modalLabel">Modal Title</h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="modalBody">
                <!-- content loaded dynamically via JavaScript -->
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                <button type="button" class="btn btn-dmu" id="modalActionBtn">Save</button>
            </div>
        </div>
    </div>
</div>

<!-- ==================================================================== -->
<!--  CONFIRMATION MODAL (yes / no)                                       -->
<!-- ==================================================================== -->
<div class="modal fade" id="confirmModal" tabindex="-1" aria-labelledby="confirmModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title" id="confirmModalLabel">Confirm Action</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="confirmModalBody">
                <p>Are you sure you want to proceed?</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-primary" id="confirmModalYesBtn">Yes</button>
            </div>
        </div>
    </div>
</div>

<!-- ==================================================================== -->
<!--  DELETE CONFIRMATION MODAL (danger action)                           -->
<!-- ==================================================================== -->
<div class="modal fade" id="deleteModal" tabindex="-1" aria-labelledby="deleteModalLabel" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-danger">
            <div class="modal-header bg-danger text-white">
                <h5 class="modal-title" id="deleteModalLabel">
                    <i class="fas fa-exclamation-triangle me-1"></i> Confirm Deletion
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body" id="deleteModalBody">
                <p>Are you sure you want to delete this item? This action cannot be undone.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn btn-danger" id="deleteModalYesBtn">
                    <i class="fas fa-trash-alt me-1"></i> Delete
                </button>
            </div>
        </div>
    </div>
</div>