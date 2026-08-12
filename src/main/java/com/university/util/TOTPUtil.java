package com.university.util;

import org.apache.commons.codec.binary.Base32;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class TOTPUtil {

    private static final String ALGORITHM = "HmacSHA1";
    private static final int DIGITS = 6;
    private static final int PERIOD = 30;

    /** Generates a new base32‑encoded secret (20 bytes). */
    public static String generateSecretKey() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[20];
        random.nextBytes(bytes);
        Base32 base32 = new Base32();
        return base32.encodeToString(bytes).replace("=", "");
    }

    /** Validates a TOTP code against the secret with ±1 time window tolerance. */
    public static boolean validateCode(String secret, String code) {
        try {
            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            long timeWindow = currentTimeSeconds / PERIOD;
            for (int offset = -1; offset <= 1; offset++) {
                String expected = generateTOTP(secret, timeWindow + offset);
                if (expected.equals(code)) {
                    return true;
                }
            }
        } catch (Exception e) {
            // log
        }
        return false;
    }

    private static String generateTOTP(String secret, long counter)
            throws NoSuchAlgorithmException, InvalidKeyException {
        Base32 base32 = new Base32();
        byte[] key = base32.decode(secret);
        byte[] data = new byte[8];
        long value = counter;
        for (int i = 8; i-- > 0; value >>>= 8) {
            data[i] = (byte) value;
        }
        Mac mac = Mac.getInstance(ALGORITHM);
        mac.init(new SecretKeySpec(key, ALGORITHM));
        byte[] hash = mac.doFinal(data);
        int offset = hash[hash.length - 1] & 0xF;
        int binary = ((hash[offset] & 0x7F) << 24) |
                     ((hash[offset + 1] & 0xFF) << 16) |
                     ((hash[offset + 2] & 0xFF) << 8) |
                     (hash[offset + 3] & 0xFF);
        int otp = binary % (int) Math.pow(10, DIGITS);
        return String.format("%0" + DIGITS + "d", otp);
    }
}