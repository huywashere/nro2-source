package nro.models.utils;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class GamePassword {

    private static final String PREFIX = "pbkdf2-sha256";
    private static final String LEGACY_WEB_PREFIX = "pbkdf2";
    private static final int ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private GamePassword() {
    }

    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }

        byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        byte[] key = deriveKey(password, salt);
        return PREFIX + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(key);
    }

    public static boolean verify(String storedPassword, String password) {
        if (storedPassword == null || password == null) {
            return false;
        }

        boolean canonical = storedPassword.startsWith(PREFIX + "$");
        boolean legacyWeb = storedPassword.startsWith(LEGACY_WEB_PREFIX + "$");
        if (!canonical && !legacyWeb) {
            return MessageDigest.isEqual(
                    storedPassword.getBytes(StandardCharsets.UTF_8),
                    password.getBytes(StandardCharsets.UTF_8));
        }

        String[] parts = storedPassword.split("\\$", -1);
        if (parts.length != 4) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);
            if ((canonical && iterations != ITERATIONS)
                    || (legacyWeb && (iterations < 120000 || iterations > 1000000))) {
                return false;
            }
            Base64.Decoder decoder = canonical ? Base64.getDecoder() : Base64.getUrlDecoder();
            byte[] salt = decoder.decode(parts[2]);
            byte[] expectedKey = decoder.decode(parts[3]);
            if (salt.length != SALT_LENGTH || expectedKey.length != KEY_LENGTH) {
                return false;
            }
            return MessageDigest.isEqual(expectedKey, deriveKey(password, salt, iterations));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private static byte[] deriveKey(String password, byte[] salt) {
        return deriveKey(password, salt, ITERATIONS);
    }

    private static byte[] deriveKey(String password, byte[] salt, int iterations) {
        char[] passwordChars = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(passwordChars, salt, iterations, KEY_LENGTH * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Unable to hash password", ex);
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(passwordChars, '\0');
        }
    }
}
