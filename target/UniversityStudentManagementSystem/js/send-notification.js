document.addEventListener("DOMContentLoaded", function () {
    const form = document.getElementById("sendForm");
    const submitBtn = document.getElementById("submitBtn");
    const messageField = document.getElementById("message");
    const charCount = document.getElementById("charCount");
    const userIdsField = document.getElementById("userIds");
    const recipientCount = document.getElementById("recipientCount");

    if (!form) return;

    // Message character counter
    function updateCharCount() {
        if (messageField && charCount) {
            charCount.textContent = messageField.value.length;
        }
    }
    updateCharCount();
    messageField?.addEventListener("input", updateCharCount);

    // Recipient counter (valid numeric IDs)
    function updateRecipientCount() {
        if (!userIdsField || !recipientCount) return;
        const raw = userIdsField.value.trim();
        if (raw === "") {
            recipientCount.textContent = "0";
            return;
        }
        const ids = raw.split(",")
            .map(id => id.trim())
            .filter(id => /^\d+$/.test(id));
        const uniqueCount = new Set(ids).size;
        recipientCount.textContent = uniqueCount;
    }
    updateRecipientCount();
    userIdsField?.addEventListener("input", updateRecipientCount);

    // Prevent double submission
    form.addEventListener("submit", function (event) {
        if (!form.checkValidity()) {
            event.preventDefault();
            event.stopPropagation();
            form.classList.add("was-validated");
            return;
        }

        if (submitBtn.dataset.submitting === "true") {
            event.preventDefault();
            return;
        }

        submitBtn.dataset.submitting = "true";
        submitBtn.disabled = true;
        submitBtn.innerHTML = '<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> Sending...';
    });
});