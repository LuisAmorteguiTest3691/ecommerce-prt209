package com.thomasgreg.ecommerce.application.helpers;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordHelper {

    private static final int ITERATIONS = 210_000;
    private static final int SALT_SIZE = 16;
    private static final int HASH_SIZE = 32;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHelper() {
    }

    public static String hashPassword(String password) {
        byte[] salt = new byte[SALT_SIZE];
        RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERATIONS);

        ByteBuffer buffer = ByteBuffer.allocate(4 + SALT_SIZE + HASH_SIZE);
        buffer.putInt(ITERATIONS).put(salt).put(hash);
        return Base64.getEncoder().encodeToString(buffer.array());
    }

    public static boolean verify(String password, String storedHash) {
        byte[] data = Base64.getDecoder().decode(storedHash);
        if (data.length != 4 + SALT_SIZE + HASH_SIZE) {
            return false;
        }

        ByteBuffer buffer = ByteBuffer.wrap(data);
        int iterations = buffer.getInt();
        byte[] salt = new byte[SALT_SIZE];
        byte[] expectedHash = new byte[HASH_SIZE];
        buffer.get(salt).get(expectedHash);

        byte[] actualHash = pbkdf2(password, salt, iterations);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_SIZE * 8);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No fue posible procesar la contraseña", e);
        }
    }
}