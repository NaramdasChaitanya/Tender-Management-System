package com.hit.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void hashVerifiesTheOriginalPassword() {
        String hash = PasswordUtil.hash("Admin@123");
        assertTrue(PasswordUtil.matches("Admin@123", hash));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertFalse(PasswordUtil.matches("wrong", PasswordUtil.hash("Admin@123")));
    }

    @Test
    void saltsDifferBetweenHashes() {
        assertNotEquals(PasswordUtil.hash("same"), PasswordUtil.hash("same"));
    }

    @Test
    void malformedHashIsRejected() {
        assertFalse(PasswordUtil.matches("anything", "plaintext"));
        assertFalse(PasswordUtil.matches("anything", null));
    }
}