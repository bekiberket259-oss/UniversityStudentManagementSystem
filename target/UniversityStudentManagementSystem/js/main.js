/**
 * DMU Student Portal – Main Application Script
 * =============================================
 * - Centralised fetch helper (DMU.apiFetch) with CSRF, timeout, abort, 401 handling
 * - DataTables initialisation (server‑side ready, no XHR monkey‑patching)
 * - Dashboard charts (Chart.js) with safe JSON parsing
 * - Unread notification polling via DMU.apiFetch
 * - Confirmation dialogs (SweetAlert2 / native fallback)
 * - Auto‑dismiss alerts
 * - Bootstrap tooltips & popovers
 * - Search form enhancements
 * - Toast notifications built with DOM nodes (no innerHTML)
 *
 * Requires:
 *   Bootstrap 5 (bundle.min.js)
 *   Chart.js (optional)
 *   DataTables + Buttons (optional)
 *   SweetAlert2 (optional)
 *
 * Usage:
 *   <script src="js/main.js" defer></script>
 *   <meta name="_csrf" content="${sessionScope.csrfToken}">
 *   <meta name="_csrf_header" content="X-CSRF-TOKEN">
 *   <body data-context-path="${pageContext.request.contextPath}">
 */

(function () {
    'use strict';

    // ---------- Shortcuts ----------
    const $ = (sel, ctx = document) => ctx.querySelector(sel);
    const $$ = (sel, ctx = document) => [...ctx.querySelectorAll(sel)];

    const contextPath = document.body.dataset.contextPath || '';

    // ---------- Namespace ----------
    const DMU = window.DMU || {};

    // ==================================================================
    //  CSRF TOKEN (read from <meta> tags)
    // ==================================================================
    function getCsrfToken() {
        const meta = $('meta[name="_csrf"]');
        return meta ? meta.getAttribute('content') : '';
    }
    function getCsrfHeaderName() {
        const meta = $('meta[name="_csrf_header"]');
        return meta ? meta.getAttribute('content') : 'X-CSRF-TOKEN';
    }

    // ==================================================================
    //  CENTRALISED FETCH WRAPPER – DMU.apiFetch
    // ==================================================================
    const pendingControllers = new Map();

    /**
     * Fetch with automatic CSRF header, timeout, abort, and 401 handling.
     * @param {string} url – relative or absolute URL (relative to contextPath)
     * @param {object} [options] – standard fetch options + optional `timeout` in ms
     * @returns {Promise<Response>}
     */
    DMU.apiFetch = async function (url, options = {}) {
        // Resolve relative URL
        if (!url.startsWith('http') && !url.startsWith('/')) {
            url = `${contextPath}/${url.replace(/^\//, '')}`;
        }

        const controller = new AbortController();
        const signal = controller.signal;
        const timeout = options.timeout || 15000;   // 15 s default

        // Cancel any previous request to the same endpoint (for polling etc.)
        if (pendingControllers.has(url)) {
            pendingControllers.get(url).abort();
        }
        pendingControllers.set(url, controller);

        const headers = new Headers(options.headers || {});
        headers.set(getCsrfHeaderName(), getCsrfToken());
        headers.set('Accept', 'application/json');

        const fetchOptions = {
            ...options,
            headers,
            signal
        };

        // Timeout fallback
        const timer = setTimeout(() => controller.abort(), timeout);

        let response;
        try {
            response = await fetch(url, fetchOptions);
        } catch (err) {
            if (err.name === 'AbortError') {
                // request was aborted (timeout or manual)
                throw new Error('Request cancelled or timed out');
            }
            throw err;
        } finally {
            clearTimeout(timer);
            pendingControllers.delete(url);
        }

        // Handle session expiry (401)
        if (response.status === 401) {
            // Redirect to login (applies to all AJAX calls)
            window.location.href = `${contextPath}/login`;
            throw new Error('Session expired');
        }

        return response;
    };

    // ==================================================================
    //  TOAST NOTIFICATIONS (DOM‑based, no innerHTML)
    // ==================================================================
    const toastContainer = document.createElement('div');
    toastContainer.className = 'toast-container position-fixed bottom-0 end-0 p-3';
    toastContainer.setAttribute('aria-live', 'polite');
    toastContainer.setAttribute('aria-atomic', 'true');
    document.body.appendChild(toastContainer);

    /**
     * Show a Bootstrap toast.
     * @param {string} message
     * @param {'success'|'danger'|'warning'|'info'} type
     * @param {number} [delay=4000]
     */
    function showToast(message, type = 'info', delay = 4000) {
        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-bg-${type} border-0`;
        toast.setAttribute('role', 'alert');
        toast.setAttribute('aria-live', 'assertive');
        toast.setAttribute('aria-atomic', 'true');

        const flexWrap = document.createElement('div');
        flexWrap.className = 'd-flex';

        const body = document.createElement('div');
        body.className = 'toast-body';
        body.textContent = message;

        const closeBtn = document.createElement('button');
        closeBtn.type = 'button';
        closeBtn.className = 'btn-close btn-close-white me-2 m-auto';
        closeBtn.setAttribute('data-bs-dismiss', 'toast');
        closeBtn.setAttribute('aria-label', 'Close');

        flexWrap.appendChild(body);
        flexWrap.appendChild(closeBtn);
        toast.appendChild(flexWrap);
        toastContainer.appendChild(toast);

        const bsToast = new bootstrap.Toast(toast, { delay });
        bsToast.show();
        toast.addEventListener('hidden.bs.toast', () => toast.remove());
    }

    // Expose helper globally
    DMU.showToast = showToast;

    // ==================================================================
    //  DATA TABLES
    // ==================================================================
    function initDataTables() {
        if (typeof $.fn === 'undefined' || typeof $.fn.DataTable === 'undefined') return;

        $$('table.datatable').forEach((table) => {
            const opts = {
                responsive: true,
                pageLength: table.dataset.pageLength ? parseInt(table.dataset.pageLength, 10) : 25,
                lengthMenu: [[10, 25, 50, 100], [10, 25, 50, 100]],
                language: {
                    search: '_INPUT_',
                    searchPlaceholder: 'Search…',
                    paginate: {
                        first: '<i class="fas fa-angle-double-left"></i>',
                        last: '<i class="fas fa-angle-double-right"></i>',
                        previous: '<i class="fas fa-angle-left"></i>',
                        next: '<i class="fas fa-angle-right"></i>'
                    }
                }
            };

            // Export buttons
            if (table.dataset.export === 'true') {
                opts.dom = 'Bfrtip';
                opts.buttons = [
                    { extend: 'copy', className: 'btn-sm' },
                    { extend: 'csv', className: 'btn-sm' },
                    { extend: 'excel', className: 'btn-sm' },
                    { extend: 'pdf', className: 'btn-sm' }
                ];
            }

            // Server‑side AJAX – no monkey‑patching, use DataTables' built‑in ajax config
            if (table.dataset.ajaxUrl) {
                const ajaxUrl = contextPath + '/' + table.dataset.ajaxUrl.replace(/^\//, '');
                opts.serverSide = true;
                opts.ajax = {
                    url: ajaxUrl,
                    type: 'GET',
                    headers: {
                        [getCsrfHeaderName()]: getCsrfToken()
                    }
                };
            }

            $(table).DataTable(opts);
        });
    }

    // ==================================================================
    //  DASHBOARD CHARTS (safe JSON parse)
    // ==================================================================
    function parseJsonAttr(attr, fallback = []) {
        try {
            return JSON.parse(attr);
        } catch {
            return fallback;
        }
    }

    function initCharts() {
        if (typeof Chart === 'undefined') return;

        $$('canvas[data-chart-type]').forEach((canvas) => {
            const type = canvas.dataset.chartType;
            const labels = parseJsonAttr(canvas.dataset.labels);
            const data = parseJsonAttr(canvas.dataset.data);
            const title = canvas.dataset.title || '';
            const bg = parseJsonAttr(canvas.dataset.backgroundColors);
            const border = parseJsonAttr(canvas.dataset.borderColors);

            new Chart(canvas, {
                type,
                data: {
                    labels,
                    datasets: [{
                        label: title,
                        data,
                        backgroundColor: bg.length ? bg : undefined,
                        borderColor: border.length ? border : undefined,
                        borderWidth: 1
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'bottom' },
                        title: { display: !!title, text: title }
                    }
                }
            });
        });
    }

    // ==================================================================
    //  NOTIFICATION POLLING (uses DMU.apiFetch)
    // ==================================================================
    function initNotificationPolling() {
        const badge = document.getElementById('notificationBadge');
        if (!badge) return;

        const url = `${contextPath}/notification/countUnread`;

        async function updateBadge() {
            try {
                const resp = await DMU.apiFetch(url, { timeout: 10000 });
                if (!resp.ok) throw new Error('Bad response');
                const count = await resp.json();
                badge.textContent = count;
                badge.classList.toggle('d-none', count <= 0);
            } catch (err) {
                // silently fail
            }
        }

        updateBadge();
        setInterval(updateBadge, 60_000);
    }

    // ==================================================================
    //  CONFIRMATION DIALOGS
    // ==================================================================
    function initConfirmationDialogs() {
        $$('[data-confirm]').forEach((el) => {
            el.addEventListener('click', function (e) {
                e.preventDefault();
                const message = this.dataset.confirm || 'Are you sure?';
                const actionUrl = this.href || this.dataset.actionUrl;
                const form = this.closest('form');

                const proceed = () => {
                    if (form) form.submit();
                    else if (actionUrl) window.location.href = actionUrl;
                };

                if (typeof Swal !== 'undefined') {
                    Swal.fire({
                        title: 'Confirm Action',
                        text: message,
                        icon: 'warning',
                        showCancelButton: true,
                        confirmButtonColor: '#dc3545',
                        cancelButtonColor: '#6c757d',
                        confirmButtonText: 'Yes, proceed'
                    }).then((result) => {
                        if (result.isConfirmed) proceed();
                    });
                } else {
                    if (confirm(message)) proceed();
                }
            });
        });
    }

    // ==================================================================
    //  AUTO‑DISMISS ALERTS
    // ==================================================================
    function initAlertDismiss() {
        $$('.alert-success, .alert-info').forEach((alert) => {
            setTimeout(() => {
                const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
                if (bsAlert) bsAlert.close();
                else alert.remove();
            }, 5000);
        });
    }

    // ==================================================================
    //  TOOLTIPS & POPOVERS
    // ==================================================================
    function initTooltips() {
        $$('[data-bs-toggle="tooltip"]').forEach(el => new bootstrap.Tooltip(el));
        $$('[data-bs-toggle="popover"]').forEach(el => new bootstrap.Popover(el));
    }

    // ==================================================================
    //  SEARCH FORM ENHANCEMENTS
    // ==================================================================
    function initSearchForms() {
        $$('form.search-form').forEach((form) => {
            form.addEventListener('submit', function (e) {
                const input = this.querySelector('input[type="search"], input[name="q"]');
                if (input && input.value.trim() === '') {
                    e.preventDefault();
                }
            });
        });
    }

    // ==================================================================
    //  PASSIVE EVENT LISTENERS (performance)
    // ==================================================================
    window.addEventListener('scroll', () => {}, { passive: true });
    window.addEventListener('touchstart', () => {}, { passive: true });

    // ==================================================================
    //  INITIALISATION
    // ==================================================================
    DMU.App = {
        init() {
            initDataTables();
            initCharts();
            initNotificationPolling();
            initConfirmationDialogs();
            initAlertDismiss();
            initTooltips();
            initSearchForms();
        }
    };

    document.addEventListener('DOMContentLoaded', () => DMU.App.init());

    window.DMU = DMU;
})();