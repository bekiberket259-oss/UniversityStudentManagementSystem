/**
 * DMU Student Portal – UX Utility Script
 * =======================================
 * - Dark mode (Bootstrap 5.3 data-bs-theme, localStorage, OS preference)
 * - Password visibility toggle (multiple fields via data attributes)
 * - Form double‑submission prevention + loading overlay
 * - Caps Lock detection
 * - Auto‑redirect countdown (respects page visibility)
 * - Safe keyboard shortcuts (Escape only when not in input)
 * - Accessibility (ARIA updates, reduced‑motion support)
 * - Service Worker (PWA) registration
 * - Modular namespace (DMU)
 *
 * Usage:
 *   <script src="js/ux.js" defer></script>
 *   <body data-context-path="${pageContext.request.contextPath}"
 *         data-authenticated="${authenticated ? 'true' : 'false'}">
 */

(function () {
    'use strict';

    // ---------- Shortcuts ----------
    const $ = (sel, ctx = document) => ctx.querySelector(sel);
    const $$ = (sel, ctx = document) => [...ctx.querySelectorAll(sel)];

    // ---------- Namespace ----------
    const DMU = {
        contextPath: document.body.dataset.contextPath || '',
        authenticated: document.body.dataset.authenticated === 'true',
        reduceMotion: window.matchMedia('(prefers-reduced-motion: reduce)').matches,

        // Helper – get target URL based on auth state
        getTargetUrl: function () {
            return this.authenticated
                ? `${this.contextPath}/dashboard`
                : `${this.contextPath}/login`;
        },

        // =====================
        //  THEME (Dark mode)
        // =====================
        theme: {
            init: function () {
                const toggle = $('#darkModeToggle');
                const icon = toggle?.querySelector('i');
                const html = document.documentElement;

                // Apply saved theme or OS default
                const saved = localStorage.getItem('dmuTheme');
                if (saved === 'dark') {
                    html.setAttribute('data-bs-theme', 'dark');
                    if (icon) icon.classList.replace('fa-moon', 'fa-sun');
                } else if (!saved) {
                    if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
                        html.setAttribute('data-bs-theme', 'dark');
                        if (icon) icon.classList.replace('fa-moon', 'fa-sun');
                    }
                }

                // Toggle click
                if (toggle) {
                    toggle.addEventListener('click', () => {
                        const isDark = html.getAttribute('data-bs-theme') === 'dark';
                        html.setAttribute('data-bs-theme', isDark ? 'light' : 'dark');
                        localStorage.setItem('dmuTheme', isDark ? 'light' : 'dark');
                        if (icon) {
                            icon.classList.replace(isDark ? 'fa-sun' : 'fa-moon',
                                                  isDark ? 'fa-moon' : 'fa-sun');
                        }
                    });
                }

                // Listen for OS theme changes (only when user hasn't chosen)
                window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
                    if (!localStorage.getItem('dmuTheme')) {
                        html.setAttribute('data-bs-theme', e.matches ? 'dark' : 'light');
                        if (icon) {
                            icon.classList.replace(e.matches ? 'fa-moon' : 'fa-sun',
                                                  e.matches ? 'fa-sun' : 'fa-moon');
                        }
                    }
                });
            }
        },

        // ===========================
        //  PASSWORD VISIBILITY TOGGLE
        // ===========================
        password: {
            init: function () {
                $$('[data-password-toggle]').forEach((btn) => {
                    btn.addEventListener('click', function () {
                        const targetId = this.getAttribute('data-password-toggle');
                        const input = document.getElementById(targetId);
                        if (!input) return;

                        const isVisible = input.type === 'text';
                        input.type = isVisible ? 'password' : 'text';

                        const icon = this.querySelector('i');
                        if (icon) {
                            icon.classList.replace(isVisible ? 'fa-eye-slash' : 'fa-eye',
                                                  isVisible ? 'fa-eye' : 'fa-eye-slash');
                        }

                        // ARIA updates
                        this.setAttribute('aria-pressed', isVisible ? 'false' : 'true');
                        this.setAttribute('aria-label', isVisible ? 'Show password' : 'Hide password');
                    });
                });
            }
        },

        // ===========================
        //  FORMS (anti‑double‑submit)
        // ===========================
        forms: {
            init: function () {
                $$('form').forEach((form) => {
                    form.addEventListener('submit', function (event) {
                        if (this.dataset.submitted === 'true') {
                            event.preventDefault();
                            return;
                        }
                        this.dataset.submitted = 'true';

                        const submitBtn = this.querySelector('button[type="submit"]');
                        if (submitBtn) {
                            submitBtn.disabled = true;
                            const btnText = submitBtn.querySelector('span[id$="Text"]');
                            if (btnText) btnText.textContent = 'Please wait…';
                        }

                        const overlay = document.getElementById('loadingOverlay');
                        if (overlay) overlay.classList.add('show');
                    });
                });
            },

            reset: function (form) {
                form.dataset.submitted = 'false';
                const submitBtn = form.querySelector('button[type="submit"]');
                if (submitBtn) submitBtn.disabled = false;
                const overlay = document.getElementById('loadingOverlay');
                if (overlay) overlay.classList.remove('show');
            }
        },

        // ===================
        //  CAPS LOCK WARNING
        // ===================
        capsLock: {
            init: function () {
                const warn = $('#capsLockWarning');
                if (!warn) return;

                const handler = function (e) {
                    warn.hidden = !e.getModifierState('CapsLock');
                };
                $$('input[type="password"]').forEach((input) => {
                    input.addEventListener('keyup', handler);
                    input.addEventListener('focus', handler);
                });
            }
        },

        // ===================
        //  COUNTDOWN (error)
        // ===================
        countdown: {
            init: function () {
                const el = $('#countdown');
                if (!el) return;

                let seconds = Math.max(parseInt(el.textContent, 10) || 10, 0);
                let interval;
                const target = DMU.getTargetUrl();

                const tick = () => {
                    seconds = Math.max(seconds - 1, 0);
                    el.textContent = seconds;
                    if (seconds <= 0) {
                        clearInterval(interval);
                        window.location.href = target;
                    }
                };

                interval = setInterval(tick, 1000);

                // Pause when tab is hidden
                document.addEventListener('visibilitychange', () => {
                    if (document.hidden) {
                        clearInterval(interval);
                    } else {
                        interval = setInterval(tick, 1000);
                    }
                });
            }
        },

        // ===================
        //  KEYBOARD SHORTCUTS
        // ===================
        keyboard: {
            init: function () {
                document.addEventListener('keydown', (e) => {
                    if (e.key === 'Escape') {
                        const tag = document.activeElement?.tagName;
                        // don't redirect while typing
                        if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;
                        e.preventDefault();
                        window.location.href = DMU.getTargetUrl();
                    }
                });
            }
        },

        // ===================
        //  AUTO‑FOCUS
        // ===================
        focus: {
            init: function () {
                const username = $('#username');
                if (username) {
                    setTimeout(() => username.focus(), 100);
                }
            }
        },

        // ===================
        //  PWA – Service Worker
        // ===================
        pwa: {
            register: function () {
                if ('serviceWorker' in navigator) {
                    const scope = DMU.contextPath || '/';
                    navigator.serviceWorker.register(`${scope}/service-worker.js`, { scope: '/' })
                        .then(reg => console.log('[PWA] Service worker registered with scope:', reg.scope))
                        .catch(err => console.warn('[PWA] Service worker registration failed:', err));
                }
            }
        },

        // ===================
        //  INIT
        // ===================
        init: function () {
            if (this.reduceMotion) {
                document.documentElement.classList.add('reduced-motion');
            }

            this.theme.init();
            this.password.init();
            this.forms.init();
            this.capsLock.init();
            this.countdown.init();
            this.keyboard.init();
            this.focus.init();
            this.pwa.register();   // <-- registers the service worker
        }
    };

    // ---------- Boot ----------
    document.addEventListener('DOMContentLoaded', () => DMU.init());

    // Expose globally
    window.DMU = DMU;
})();