/**
 * DMU Student Portal – Admin Announcement Page Script
 * =====================================================
 * Provides interactive behaviour for the Send Announcement page:
 * - Character counter
 * - Recipient card selection → department / campus visibility
 * - Schedule fields toggle
 * - Preview builder (secure, uses textContent/escape)
 * - Confirmation modal before sending
 * - Save Draft support
 * - Form validation (Bootstrap)
 */

(function () {
    'use strict';

    document.addEventListener('DOMContentLoaded', function () {
        // ---------- DOM elements ----------
        const form = document.getElementById('announcementForm');
        const messageEl = document.getElementById('message');
        const charCountEl = document.getElementById('charCount');
        const subjectEl = document.getElementById('subject');
        const typeEl = document.getElementById('announcementType');
        const priorityEl = document.getElementById('priority');
        const sendEmailCheck = document.getElementById('sendEmail');
        const sendInAppCheck = document.getElementById('sendInApp');
        const previewBtn = document.getElementById('previewBtn');
        const previewPanel = document.getElementById('previewPanel');
        const sendBtn = document.getElementById('sendBtn');
        const saveDraftBtn = document.getElementById('saveDraftBtn');
        const confirmModalEl = document.getElementById('confirmSendModal');
        const confirmBody = document.getElementById('confirmModalBody');
        const confirmSendBtn = document.getElementById('confirmSendBtn');
        const scheduleFields = document.getElementById('scheduleFields');
        const deliverNowRadio = document.getElementById('deliverNow');
        const deliverScheduleRadio = document.getElementById('deliverSchedule');
        const deptSelector = document.getElementById('departmentSelector');
        const campSelector = document.getElementById('campusSelector');
        const recipientRadios = document.querySelectorAll('input[name="recipients"]');

        // ---------- Character counter ----------
        if (messageEl && charCountEl) {
            charCountEl.textContent = messageEl.value.length || 0;
            messageEl.addEventListener('input', function () {
                charCountEl.textContent = this.value.length;
            });
        }

        // ---------- Recipient selection → show/hide department/campus ----------
        function toggleRecipientExtras() {
            const selected = document.querySelector('input[name="recipients"]:checked');
            if (!selected) return;
            const value = selected.value;
            if (deptSelector) deptSelector.classList.toggle('d-none', value !== 'DEPARTMENT');
            if (campSelector) campSelector.classList.toggle('d-none', value !== 'CAMPUS');
        }

        if (recipientRadios.length) {
            recipientRadios.forEach(function (r) {
                r.addEventListener('change', toggleRecipientExtras);
            });
            // initial call in case of form repopulation
            toggleRecipientExtras();
        }

        // ---------- Schedule fields toggle ----------
        function toggleScheduleFields() {
            if (deliverScheduleRadio && scheduleFields) {
                if (deliverScheduleRadio.checked) {
                    scheduleFields.classList.remove('d-none');
                } else {
                    scheduleFields.classList.add('d-none');
                }
            }
        }

        if (deliverNowRadio && deliverScheduleRadio) {
            deliverNowRadio.addEventListener('change', toggleScheduleFields);
            deliverScheduleRadio.addEventListener('change', toggleScheduleFields);
            // initial state
            toggleScheduleFields();
        }

        // ---------- Secure HTML escape ----------
        function escapeHtml(text) {
            var div = document.createElement('div');
            div.appendChild(document.createTextNode(text));
            return div.innerHTML;
        }

        // ---------- Build preview ----------
        function buildPreview() {
            var subject = subjectEl ? subjectEl.value.trim() : '';
            var type = typeEl ? typeEl.value : 'GENERAL';
            var priority = priorityEl ? priorityEl.value : 'NORMAL';
            var message = messageEl ? messageEl.value.trim() : '';
            var sendEmail = sendEmailCheck ? sendEmailCheck.checked : false;

            if (!subject && !message) {
                previewPanel.innerHTML = '<div class="text-muted text-center py-5"><i class="fas fa-envelope-open fa-3x mb-3"></i><p>Announcement preview will appear here.</p><small>Fill in the subject and message and click <strong>Preview</strong>.</small></div>';
                return;
            }

            var html = '<div class="border rounded p-3">';
            if (priority === 'URGENT') {
                html += '<div class="alert alert-danger py-1 small mb-2"><i class="fas fa-exclamation-circle"></i> URGENT</div>';
            } else if (priority === 'HIGH') {
                html += '<div class="alert alert-warning py-1 small mb-2"><i class="fas fa-arrow-up"></i> HIGH PRIORITY</div>';
            }
            html += '<span class="badge bg-info">' + escapeHtml(type) + '</span>';
            html += '<h5 class="mt-2">' + escapeHtml(subject) + '</h5>';
            html += '<hr>';
            html += '<p style="white-space: pre-wrap;">' + escapeHtml(message) + '</p>';
            if (sendEmail) {
                html += '<div class="alert alert-info py-1 small mt-2 mb-0"><i class="fas fa-envelope"></i> Will be sent by email.</div>';
            }
            html += '</div>';
            previewPanel.innerHTML = html;
        }

        if (previewBtn) {
            previewBtn.addEventListener('click', buildPreview);
        }

        // ---------- Confirmation modal before actual submit ----------
        if (form && confirmModalEl && confirmSendBtn) {
            form.addEventListener('submit', function (e) {
                e.preventDefault();

                // Gather data for confirmation
                var selectedRadio = document.querySelector('input[name="recipients"]:checked');
                var recipientsLabel = selectedRadio ? selectedRadio.parentElement.querySelector('label').textContent.trim() : 'Unknown';
                var card = selectedRadio ? selectedRadio.closest('.recipient-card') : null;
                var estimatedCount = card ? card.getAttribute('data-count') : '?';
                var subject = subjectEl ? subjectEl.value.trim() : '(No subject)';
                var type = typeEl ? typeEl.value : 'GENERAL';
                var priority = priorityEl ? priorityEl.value : 'NORMAL';
                var sendEmail = sendEmailCheck ? sendEmailCheck.checked : false;
                var schedule = deliverScheduleRadio && deliverScheduleRadio.checked ? 'Scheduled' : 'Immediately';

                var html = '<p>You are about to send this announcement:</p>';
                html += '<table class="table table-sm"><tbody>';
                html += '<tr><td><strong>Subject:</strong></td><td>' + escapeHtml(subject) + '</td></tr>';
                html += '<tr><td><strong>Type:</strong></td><td>' + escapeHtml(type) + '</td></tr>';
                html += '<tr><td><strong>Priority:</strong></td><td>' + escapeHtml(priority) + '</td></tr>';
                html += '<tr><td><strong>Recipients:</strong></td><td>' + escapeHtml(recipientsLabel) + ' (&asymp;' + escapeHtml(estimatedCount) + ' recipients)</td></tr>';
                html += '<tr><td><strong>Delivery:</strong></td><td>' + schedule + (sendEmail ? ' + Email' : '') + '</td></tr>';
                html += '</tbody></table>';
                html += '<p class="mb-0 text-danger"><strong>This action cannot be undone. Are you sure?</strong></p>';

                confirmBody.innerHTML = html;
                var confirmModal = new bootstrap.Modal(confirmModalEl);
                confirmModal.show();

                // When user confirms, actually submit the form
                confirmSendBtn.onclick = function () {
                    sendBtn.disabled = true;
                    sendBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span> Sending…';
                    form.submit();
                };
            });
        }

        // ---------- Save Draft (append hidden field and submit) ----------
        if (saveDraftBtn && form) {
            saveDraftBtn.addEventListener('click', function () {
                var draftInput = document.createElement('input');
                draftInput.type = 'hidden';
                draftInput.name = 'action';
                draftInput.value = 'saveDraft';
                form.appendChild(draftInput);
                form.submit();
            });
        }

        // ---------- Bootstrap form validation ----------
        if (form) {
            form.addEventListener('invalid', function (e) {
                e.preventDefault();
                form.classList.add('was-validated');
            }, true);
        }
    });
})();