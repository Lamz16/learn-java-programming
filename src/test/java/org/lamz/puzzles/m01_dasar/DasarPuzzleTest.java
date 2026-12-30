package org.lamz.puzzles.m01_dasar;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DasarPuzzleTest {

    @Test
    void shouldClassifyHttpStatus() {
        assertEquals("SUCCESS", DasarPuzzle.classifyHttpStatus(200));
        assertEquals("SUCCESS", DasarPuzzle.classifyHttpStatus(201));
        assertEquals("CLIENT_ERROR", DasarPuzzle.classifyHttpStatus(404));
        assertEquals("SERVER_ERROR", DasarPuzzle.classifyHttpStatus(503));
        assertEquals("OTHER", DasarPuzzle.classifyHttpStatus(302));
    }

    @Test
    void shouldCompareWrapperIntegersSafely() {
        assertTrue(DasarPuzzle.areSameIntegerValue(100, 100));
        assertTrue(DasarPuzzle.areSameIntegerValue(1000, 1000));
        assertTrue(DasarPuzzle.areSameIntegerValue(null, null));
        assertFalse(DasarPuzzle.areSameIntegerValue(1000, null));
        assertFalse(DasarPuzzle.areSameIntegerValue(1000, 1001));
    }

    @Test
    void shouldDetectIntegerOverflow() {
        assertEquals(15, DasarPuzzle.safeSum(1, 2, 3, 4, 5));
        assertEquals(0, DasarPuzzle.safeSum());
        assertThrows(ArithmeticException.class, () -> DasarPuzzle.safeSum(Integer.MAX_VALUE, 1));
    }

    @Test
    void shouldCheckPalindrome() {
        assertTrue(DasarPuzzle.isPalindrome("Kasur ini rusak"));
        assertTrue(DasarPuzzle.isPalindrome("level"));
        assertFalse(DasarPuzzle.isPalindrome("java"));
        assertFalse(DasarPuzzle.isPalindrome("   "));
        assertFalse(DasarPuzzle.isPalindrome(null));
    }

    @Test
    void shouldComputeFactorial() {
        assertEquals(1L, DasarPuzzle.factorial(0));
        assertEquals(120L, DasarPuzzle.factorial(5));
        assertThrows(IllegalArgumentException.class, () -> DasarPuzzle.factorial(-1));
    }
}
