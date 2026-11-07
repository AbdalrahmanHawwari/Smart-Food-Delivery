package com.mycompany.FoodDeliveryDashboard.infrastructure.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility class providing secure password hashing and verification services
 * using the PBKDF2WithHmacSHA256 algorithm within the Food Delivery Dashboard application.
 * Handles secure random salt generation, iteration configuration, and constant-time hash comparisons.
 */
public final class PasswordHasher {

    /** The cryptographic algorithm used for password hashing and key derivation. */
    private static final String ALGORITHM =
            "PBKDF2WithHmacSHA256";

    /** The number of hashing iterations to enhance security against brute-force attacks. */
    private static final int ITERATIONS = 210000;

    /** The byte length used for generating secure cryptographic salts. */
    private static final int SALT_LENGTH = 16;

    /** The derived key length in bits for the password hash. */
    private static final int KEY_LENGTH = 256;

    /** Secure random number generator for creating salts. */
    private static final SecureRandom RANDOM =
            new SecureRandom();

    /**
     * Private constructor to prevent instantiation of this utility security class.
     */
    private PasswordHasher() {
    }

    /**
     * Generates a secure cryptographic hash for the given plain-text password
     * incorporating a randomly generated salt and configured iterations.
     *
     * @param password The raw plain-text password string.
     * @return A formatted storage string containing the algorithm identifier, iterations, salt, and hash.
     * @throws IllegalArgumentException if the password is null or empty.
     */
    public static String hash(String password) {

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password cannot be empty."
            );
        }

        byte[] salt = new byte[SALT_LENGTH];

        RANDOM.nextBytes(salt);

        byte[] passwordHash = generateHash(
                password.toCharArray(),
                salt,
                ITERATIONS
        );

        return "PBKDF2$"
                + ITERATIONS
                + "$"
                + Base64.getEncoder().encodeToString(salt)
                + "$"
                + Base64.getEncoder().encodeToString(passwordHash);
    }

    /**
     * Verifies a plain-text password against a previously generated and stored hash string.
     *
     * @param password   The raw plain-text password to verify.
     * @param storedHash The formatted hash string retrieved from persistent storage.
     * @return true if the password matches the stored hash, false otherwise.
     */
    public static boolean verify(
            String password,
            String storedHash) {

        if (password == null
                || password.isEmpty()
                || storedHash == null
                || storedHash.isEmpty()) {

            return false;
        }

        try {

            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4
                    || !"PBKDF2".equals(parts[0])) {

                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 10000
                    || iterations > 1000000) {

                return false;
            }

            byte[] salt =
                    Base64.getDecoder().decode(parts[2]);

            byte[] expectedHash =
                    Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {

                return false;
            }

            byte[] actualHash = generateHash(
                    password.toCharArray(),
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    /**
     * Helper method to derive a secret key hash from a password, salt, and iteration count
     * using PBEKeySpec and SecretKeyFactory. Clears sensitive password data from memory upon completion.
     *
     * @param password   The password character array.
     * @param salt       The cryptographic salt byte array.
     * @param iterations The number of derivation iterations.
     * @return A byte array representing the derived password hash.
     * @throws IllegalStateException if the hashing algorithm is unsupported or fails.
     */
    private static byte[] generateHash(
            char[] password,
            byte[] salt,
            int iterations) {

        PBEKeySpec specification = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(ALGORITHM);

            return factory.generateSecret(specification).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Password hashing operation failed.",
                    e
            );

        } finally {

            specification.clearPassword();

            Arrays.fill(password, '\0');
        }
    }
}