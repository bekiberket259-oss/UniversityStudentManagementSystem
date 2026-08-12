package com.university.security;

import com.university.util.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

/**
 * AES‑256‑GCM encryption / decryption for sensitive data at rest.
 * The encryption key is loaded from security.properties (aes.encryption.key)
 * or from the environment variable AES_ENCRYPTION_KEY. If neither is found,
 * a temporary key is generated (not suitable for production!).
 */
public final class EncryptionUtil {

    private static final Logger logger = LoggerFactory.getLogger(EncryptionUtil.class);
    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;
    private static final int GCM_TAG_LENGTH = 128;
    private static SecretKey secretKey;

    static {
        try {
            String keyBase64 = null;
            // 1. Try system environment variable
            keyBase64 = System.getenv("AES_ENCRYPTION_KEY");
            // 2. Try properties file
            if (keyBase64 == null || keyBase64.isBlank()) {
                try {
                    Properties props = ConfigReader.loadProperties("security.properties");
                    keyBase64 = ConfigReader.getProperty(props, "aes.encryption.key", null);
                } catch (Exception ignored) {}
            }
            if (keyBase64 != null && !keyBase64.isBlank()) {
                byte[] keyBytes = Base64.getDecoder().decode(keyBase64);
                secretKey = new SecretKeySpec(keyBytes, "AES");
                logger.info("AES encryption key loaded from configuration.");
            } else {
                logger.error("AES encryption key not configured! Generating temporary key – data will be lost on restart.");
                KeyGenerator keyGen = KeyGenerator.getInstance("AES");
                keyGen.init(256);
                secretKey = keyGen.generateKey();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialise AES encryption key", e);
        }
    }

    private EncryptionUtil() {}

    /**
     * Encrypts a plain text string. The output is a Base64 string containing the IV and ciphertext.
     */
    public static String encrypt(String plainText) {
        if (plainText == null) return null;
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            new SecureRandom().nextBytes(iv);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);

            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, spec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            // Prepend IV
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            logger.error("Encryption failed", e);
            throw new RuntimeException("Encryption error", e);
        }
    }

    /**
     * Decrypts a previously encrypted string.
     */
    public static String decrypt(String encryptedBase64) {
        if (encryptedBase64 == null) return null;
        try {
            byte[] combined = Base64.getDecoder().decode(encryptedBase64);
            byte[] iv = new byte[GCM_IV_LENGTH];
            byte[] encrypted = new byte[combined.length - GCM_IV_LENGTH];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_LENGTH);
            System.arraycopy(combined, GCM_IV_LENGTH, encrypted, 0, encrypted.length);

            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec);
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("Decryption failed", e);
            throw new RuntimeException("Decryption error", e);
        }
    }
}