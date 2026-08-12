package com.university.security.password;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates a plain‑text password against the configured policy.
 */
public class PasswordValidator {

    private static final Logger logger = LoggerFactory.getLogger(PasswordValidator.class);
    private final PasswordPolicy policy;

    public PasswordValidator() {
        this(new PasswordPolicy());
    }

    public PasswordValidator(PasswordPolicy policy) {
        this.policy = policy;
    }

    /**
     * Throws {@link PasswordValidationException} if the password does not meet the policy.
     */
    public void validate(String password) {
        List<String> errors = new ArrayList<>();
        if (password == null || password.isBlank()) {
            errors.add("Password must not be blank");
        } else {
            if (password.length() < policy.getMinLength()) {
                errors.add("Must be at least " + policy.getMinLength() + " characters");
            }
            if (policy.isRequireUppercase() && !password.matches(".*[A-Z].*")) {
                errors.add("Must contain at least one uppercase letter");
            }
            if (policy.isRequireLowercase() && !password.matches(".*[a-z].*")) {
                errors.add("Must contain at least one lowercase letter");
            }
            if (policy.isRequireDigit() && !password.matches(".*\\d.*")) {
                errors.add("Must contain at least one digit");
            }
            if (policy.isRequireSpecial() &&
                    !password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
                errors.add("Must contain at least one special character");
            }
        }
        if (!errors.isEmpty()) {
            String message = "Password does not meet requirements: " + String.join("; ", errors);
            logger.warn("Password validation failed: {}", message);
            throw new PasswordValidationException(message);
        }
    }
}