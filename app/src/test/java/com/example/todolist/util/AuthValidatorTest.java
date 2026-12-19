package com.example.todolist.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class AuthValidatorTest {

    @Test
    public void normalizesUsername() {
        assertEquals("alice", AuthValidator.normalizeUsername("  Alice "));
        assertEquals("张三", AuthValidator.normalizeUsername("张三"));
        assertEquals("a_b123", AuthValidator.normalizeUsername("A_B123"));
        assertEquals("a".repeat(20), AuthValidator.normalizeUsername("a".repeat(20)));
        assertEquals("ab", AuthValidator.normalizeUsername("ab"));
    }

    @Test
    public void rejectsInvalidUsernames() {
        assertNull(AuthValidator.normalizeUsername(null));
        assertNull(AuthValidator.normalizeUsername(""));
        assertNull(AuthValidator.normalizeUsername("   "));
        assertNull(AuthValidator.normalizeUsername("a"));
        assertNull(AuthValidator.normalizeUsername("ab cd"));
        assertNull(AuthValidator.normalizeUsername("a-b"));
        assertNull(AuthValidator.normalizeUsername("a@b"));
        assertNull(AuthValidator.normalizeUsername("a".repeat(21)));
        assertNull(AuthValidator.normalizeUsername("\u3000\u3000"));
    }

    @Test
    public void detectsBlankInput() {
        assertTrue(AuthValidator.isBlank(null));
        assertTrue(AuthValidator.isBlank("  \t\n"));
        assertTrue(AuthValidator.isBlank("\u3000"));
        assertFalse(AuthValidator.isBlank("a"));
    }

    @Test
    public void validatesPasswordLength() {
        assertFalse(AuthValidator.isValidPassword(null));
        assertFalse(AuthValidator.isValidPassword(""));
        assertFalse(AuthValidator.isValidPassword("12345"));
        assertTrue(AuthValidator.isValidPassword("123456"));
        assertTrue(AuthValidator.isValidPassword("a".repeat(64)));
        assertFalse(AuthValidator.isValidPassword("a".repeat(65)));
    }

    @Test
    public void comparesPasswords() {
        assertTrue(AuthValidator.passwordsMatch("secret123", "secret123"));
        assertFalse(AuthValidator.passwordsMatch("secret123", "secret124"));
        assertFalse(AuthValidator.passwordsMatch(null, null));
        assertFalse(AuthValidator.passwordsMatch("secret123", null));
    }
}
