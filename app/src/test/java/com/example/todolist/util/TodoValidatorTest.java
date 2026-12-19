package com.example.todolist.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TodoValidatorTest {

    @Test
    public void nullTitleIsInvalid() {
        assertTrue(TodoValidator.isBlank(null));
        assertNull(TodoValidator.normalizeTitle(null));
    }

    @Test
    public void emptyAndWhitespaceOnlyTitlesAreInvalid() {
        assertTrue(TodoValidator.isBlank(""));
        assertTrue(TodoValidator.isBlank("   "));
        assertTrue(TodoValidator.isBlank("\t\n"));
        assertTrue(TodoValidator.isBlank("\u3000\u3000"));
        assertNull(TodoValidator.normalizeTitle("   "));
        assertNull(TodoValidator.normalizeTitle("\u3000\u3000"));
    }

    @Test
    public void surroundingWhitespaceIsRemoved() {
        assertEquals("买牛奶", TodoValidator.normalizeTitle("  买牛奶 \t"));
        assertEquals("a b", TodoValidator.normalizeTitle("\u3000a b\u3000"));
    }

    @Test
    public void internalWhitespaceIsPreserved() {
        assertEquals("写 实验 报告", TodoValidator.normalizeTitle(" 写 实验 报告 "));
    }

    @Test
    public void exactlyMaxLengthIsAccepted() {
        String title = "a".repeat(TodoValidator.MAX_TITLE_LENGTH);
        assertEquals(title, TodoValidator.normalizeTitle(title));
    }

    @Test
    public void tooLongTitleIsRejected() {
        String title = "a".repeat(TodoValidator.MAX_TITLE_LENGTH + 1);
        assertNull(TodoValidator.normalizeTitle(title));
    }

    @Test
    public void duplicateTitlesAreNotTheValidatorConcern() {
        assertEquals("同一条", TodoValidator.normalizeTitle("同一条"));
    }
}
