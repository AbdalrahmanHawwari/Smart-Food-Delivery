package com.mycompany.FoodDeliveryDashboard.infrastructure.security;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link PasswordHasher} (PBKDF2 hashing and verification).
 */
class PasswordHasherTest {

    private static final String PASSWORD = "Secret123";
    private static String storedHash;

    @BeforeAll
    static void hashOnce() {
        storedHash = PasswordHasher.hash(PASSWORD);
    }

    @Test
    void hashHasExpectedFormat() {
        assertTrue(storedHash.startsWith("PBKDF2$210000$"));
        assertTrue(storedHash.split("\\$").length == 4);
    }

    @Test
    void sameInputProducesDifferentHashesBecauseOfSalt() {
        assertNotEquals(storedHash, PasswordHasher.hash(PASSWORD));
    }

    @Test
    void verifyAcceptsCorrectPassword() {
        assertTrue(PasswordHasher.verify(PASSWORD, storedHash));
    }

    @Test
    void verifyRejectsWrongPassword() {
        assertFalse(PasswordHasher.verify("wrong-password", storedHash));
    }

    @Test
    void hashRejectsEmptyOrNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
    }

    @Test
    void verifyReturnsFalseForMissingInput() {
        assertFalse(PasswordHasher.verify(null, storedHash));
        assertFalse(PasswordHasher.verify("", storedHash));
        assertFalse(PasswordHasher.verify(PASSWORD, null));
        assertFalse(PasswordHasher.verify(PASSWORD, ""));
    }

    @Test
    void verifyReturnsFalseForMalformedHashes() {
        String[] parts = storedHash.split("\\$");
        String salt = parts[2];
        String key = parts[3];
        String shortBytes = Base64.getEncoder().encodeToString(new byte[3]);

        assertFalse(PasswordHasher.verify(PASSWORD, "plain-text"));
        assertFalse(PasswordHasher.verify(PASSWORD, "MD5$210000$" + salt + "$" + key));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$abc$" + salt + "$" + key));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$100$" + salt + "$" + key));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$2000000$" + salt + "$" + key));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$210000$" + shortBytes + "$" + key));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$210000$" + salt + "$" + shortBytes));
        assertFalse(PasswordHasher.verify(PASSWORD, "PBKDF2$210000$***$" + key));
    }
}
