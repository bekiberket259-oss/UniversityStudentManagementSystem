/**
 * DMU Portal – Auth page helper.
 * Prevents multiple submissions on the forgot‑password form.
 */
(function () {
    'use strict';
    document.addEventListener('DOMContentLoaded', function () {
        const form = document.getElementById('forgotPasswordForm');
        if (!form) return;

        form.addEventListener('submit', function () {
            const button = document.getElementById('resetButton');
            const text = document.getElementById('buttonText');
            if (button) {
                button.disabled = true;
                if (text) text.textContent = 'Sending…';
            }
        });
    });
})();