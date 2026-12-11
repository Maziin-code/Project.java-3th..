package com.autodrive.utils;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;

public class PasswordHasher {

    private static final int BCRYPT_COST = 12;

    public static String hashPassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        String normalizedPassword =
                new String(password.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        return BCrypt.hashpw(normalizedPassword, BCrypt.gensalt(BCRYPT_COST));
    }

    public static boolean verifyPassword(String password, String passwordHash) {
        if (password == null || passwordHash == null ||
                password.isEmpty() || passwordHash.isEmpty()) {
            return false;
        }

        try {
            String normalizedPassword =
                    new String(password.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
            return BCrypt.checkpw(normalizedPassword, passwordHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}