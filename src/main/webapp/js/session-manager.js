/**
 * Session timeout manager.
 * Reads session timeout from <meta name="session-timeout" content="30">
 * (value in minutes).  Shows a warning 5 minutes before expiry.
 */
(function () {
    'use strict';

    class SessionManager {
        constructor() {
            const meta = document.querySelector('meta[name="session-timeout"]');
            this.timeoutMin = meta ? parseInt(meta.getAttribute('content')) : 30;
            this.warningBefore = 5; // minutes
            this.token = document.querySelector('meta[name="_csrf"]')?.getAttribute('content') || '';
        }

        start() {
            if (this.timeoutMin <= this.warningBefore) return;
            const delay = (this.timeoutMin - this.warningBefore) * 60 * 1000;
            setTimeout(() => this.showWarning(), delay);
        }

        showWarning() {
            const toastEl = document.getElementById('sessionWarningToast');
            if (!toastEl) return;
            const bsToast = new bootstrap.Toast(toastEl);
            bsToast.show();

            // Start countdown
            let remaining = this.warningBefore * 60;
            const countdownEl = document.getElementById('sessionCountdown');
            if (countdownEl) {
                const interval = setInterval(() => {
                    remaining--;
                    const min = Math.floor(remaining / 60);
                    const sec = remaining % 60;
                    countdownEl.textContent = `${min}:${sec.toString().padStart(2, '0')}`;
                    if (remaining <= 0) clearInterval(interval);
                }, 1000);
            }
        }
    }

    // Initialize when DOM is ready
    document.addEventListener('DOMContentLoaded', () => {
        new SessionManager().start();
    });
})();