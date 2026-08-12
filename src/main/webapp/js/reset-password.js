/**
 * DMU Portal – Reset Password page helper.
 * - Password strength meter (6 levels)
 * - Password match validation
 * - ARIA state updates for password toggle buttons
 */
(function () {
    'use strict';

    document.addEventListener('DOMContentLoaded', function () {
        const newPwd = document.getElementById('newPassword');
        const confirmPwd = document.getElementById('confirmPassword');
        const form = document.getElementById('resetPasswordForm');
        const strengthBar = document.getElementById('passwordStrengthBar');
        const strengthText = document.getElementById('passwordStrengthText');

        if (!newPwd || !confirmPwd || !form) return;

        // ---------- Password strength indicator (6 levels) ----------
        const levels = ['Very weak', 'Weak', 'Fair', 'Good', 'Strong', 'Excellent'];
        const colors = ['bg-danger', 'bg-warning', 'bg-info', 'bg-primary', 'bg-success', 'bg-success'];

        newPwd.addEventListener('input', function () {
            const val = newPwd.value;
            let strength = 0;
            if (val.length >= 8)  strength++;   // minimum length
            if (val.length >= 12) strength++;   // extra length bonus
            if (val.match(/[A-Z]/)) strength++; // uppercase
            if (val.match(/[a-z]/)) strength++; // lowercase
            if (val.match(/[0-9]/)) strength++; // digit
            if (val.match(/[^A-Za-z0-9]/)) strength++; // special character

            // max index 5
            const idx = Math.min(strength, levels.length - 1);
            const width = (strength / (levels.length)) * 100;  // percentage based on max 6
            strengthBar.style.width = width + '%';
            strengthBar.setAttribute('aria-valuenow', Math.round(width));
            strengthBar.className = 'progress-bar ' + (colors[idx] || 'bg-danger');
            strengthText.textContent = levels[idx] || '';
        });

        // ---------- Password match validation ----------
        function validateMatch() {
            if (newPwd.value !== confirmPwd.value) {
                confirmPwd.setCustomValidity('Passwords do not match');
            } else {
                confirmPwd.setCustomValidity('');
            }
        }

        newPwd.addEventListener('input', validateMatch);
        confirmPwd.addEventListener('input', validateMatch);

        // ---------- Prevent form submission if passwords don't match ----------
        form.addEventListener('submit', function (e) {
            validateMatch();
            if (!form.checkValidity()) {
                e.preventDefault();
                e.stopPropagation();
                form.classList.add('was-validated');
            }
        });
    });
})();