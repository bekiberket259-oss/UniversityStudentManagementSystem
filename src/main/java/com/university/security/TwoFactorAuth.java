package com.university.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;

/**
 * TOTP (RFC 6238) generator and validator.
 * Uses HmacSHA1, 6‑digit codes, 30‑second period.
 * Secrets are generated as 20‑byte random values, Base32 encoded.
 */
public final class TwoFactorAuth {

    private static final Logger logger = LoggerFactory.getLogger(TwoFactorAuth.class);
    private static final int SECRET_BYTES = 20;
    private static final int CODE_DIGITS = 6;
    private static final int TIME_STEP_SECONDS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    // Base32 alphabet (RFC 4648)
    private static final String BASE32_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

    private TwoFactorAuth() {}

    /**
     * Generates a new random secret, Base32 encoded.
     * @return a string suitable for storage and for generating QR codes
     */
    public static String generateSecret() {
        byte[] bytes = new byte[SECRET_BYTES];
        RANDOM.nextBytes(bytes);
        return base32Encode(bytes);
    }

    /**
     * Computes the current TOTP code for the given secret.
     */
    public static String getCurrentCode(String secret) {
        long counter = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        return generateCode(secret, counter);
    }

    /**
     * Validates a TOTP code, allowing ±1 time step for clock skew.
     * @param secret the Base32‑encoded secret
     * @param code   the user‑provided code (6 digits)
     * @return true if valid
     */
    public static boolean validateCode(String secret, String code) {
        if (secret == null || code == null) return false;
        long currentStep = Instant.now().getEpochSecond() / TIME_STEP_SECONDS;
        // Check current step and one step before/after
        for (long offset = -1; offset <= 1; offset++) {
            if (generateCode(secret, currentStep + offset).equals(code)) {
                return true;
            }
        }
        return false;
    }

    // ----- Internal TOTP logic -----
    private static String generateCode(String secret, long counter) {
        byte[] key = base32Decode(secret);
        byte[] msg = new byte[8];
        for (int i = 7; i >= 0; i--) {
            msg[i] = (byte) (counter & 0xFF);
            counter >>= 8;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(msg);
            int offset = hash[hash.length - 1] & 0xF;
            int binary = ((hash[offset] & 0x7F) << 24) |
                         ((hash[offset + 1] & 0xFF) << 16) |
                         ((hash[offset + 2] & 0xFF) << 8) |
                         (hash[offset + 3] & 0xFF);
            int otp = binary % (int) Math.pow(10, CODE_DIGITS);
            return String.format("%0" + CODE_DIGITS + "d", otp);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            logger.error("TOTP generation failed", e);
            throw new RuntimeException("TOTP error", e);
        }
    }

    // ----- Base32 encoding/decoding (RFC 4648, no padding) -----
    static String base32Encode(byte[] data) {
        StringBuilder sb = new StringBuilder();
        int buffer = 0, bitsLeft = 0;
        for (byte b : data) {
            buffer = (buffer << 8) | (b & 0xFF);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                sb.append(BASE32_CHARS.charAt((buffer >> (bitsLeft - 5)) & 0x1F));
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) {
            sb.append(BASE32_CHARS.charAt((buffer << (5 - bitsLeft)) & 0x1F));
        }
        return sb.toString();
    }

    static byte[] base32Decode(String base32) {
        base32 = base32.toUpperCase().replaceAll("[^A-Z2-7]", "");
        int bits = 0, value = 0;
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        for (char c : base32.toCharArray()) {
            value = (value << 5) | BASE32_CHARS.indexOf(c);
            bits += 5;
            if (bits >= 8) {
                out.write((value >> (bits - 8)) & 0xFF);
                bits -= 8;
            }
        }
        return out.toByteArray();
    }
}