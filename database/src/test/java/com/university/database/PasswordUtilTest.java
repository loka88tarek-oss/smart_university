package com.university.database;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordUtilTest {

    @Test
    void correctPasswordVerifies() {
        String hash = PasswordUtil.hash("1234");
        assertTrue(PasswordUtil.verify("1234", hash));
    }

    @Test
    void wrongPasswordFails() {
        String hash = PasswordUtil.hash("1234");
        assertFalse(PasswordUtil.verify("4321", hash));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordUtil.hash("1234"), PasswordUtil.hash("1234"));
    }

    @Test
    void invalidHashDoesNotThrow() {
        assertFalse(PasswordUtil.verify("1234", "not-a-hash"));
        assertFalse(PasswordUtil.verify(null, null));
    }
}
