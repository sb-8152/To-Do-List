package com.example.todolist.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void generatedSaltIsRandomHex() {
        String first = PasswordHasher.generateSalt();
        String second = PasswordHasher.generateSalt();
        assertEquals(32, first.length());
        assertTrue(first.matches("[0-9a-f]+"));
        assertNotEquals(first, second);
    }

    @Test
    public void hashIsDeterministicForSamePasswordAndSalt() {
        String salt = PasswordHasher.generateSalt();
        String first = PasswordHasher.hash("secret123", salt);
        String second = PasswordHasher.hash("secret123", salt);
        assertEquals(first, second);
        assertEquals(64, first.length());
        assertTrue(first.matches("[0-9a-f]+"));
        assertNotEquals("secret123", first);
    }

    @Test
    public void verifyAcceptsOnlyCorrectPassword() {
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hash("secret123", salt);
        assertTrue(PasswordHasher.verify("secret123", salt, hash));
        assertFalse(PasswordHasher.verify("secret124", salt, hash));
        assertFalse(PasswordHasher.verify(null, salt, hash));
        assertFalse(PasswordHasher.verify("secret123", "zz", hash));
        assertFalse(PasswordHasher.verify("secret123", salt, null));
    }

    @Test
    public void differentSaltsProduceDifferentHashes() {
        String password = "secret123";
        String saltA = PasswordHasher.generateSalt();
        String saltB = PasswordHasher.generateSalt();
        assertNotEquals(PasswordHasher.hash(password, saltA),
                PasswordHasher.hash(password, saltB));
    }
}
