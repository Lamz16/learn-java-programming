package org.lamz.puzzles.m05_collection;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollectionPuzzleTest {

    @Test
    void shouldDeduplicatePreservingOrder() {
        List<String> result = CollectionPuzzle.deduplicatePreserveOrder(List.of("b", "a", "b", "c", "a"));
        assertEquals(List.of("b", "a", "c"), result);
        assertThrows(UnsupportedOperationException.class, () -> result.add("d"));
    }

    @Test
    void shouldCountWordFrequency() {
        Map<String, Integer> freq = CollectionPuzzle.countWordFrequency(
            Arrays.asList("Java", "spring", "JAVA", "  ", null, "Spring", "java")
        );
        assertEquals(3, freq.get("java"));
        assertEquals(2, freq.get("spring"));
        assertEquals(2, freq.size());
    }

    @Test
    void shouldValidateBalancedBrackets() {
        assertTrue(CollectionPuzzle.isBalancedBrackets("{[()]}"));
        assertTrue(CollectionPuzzle.isBalancedBrackets("()[]{}"));
        assertFalse(CollectionPuzzle.isBalancedBrackets("{[(])}"));
        assertFalse(CollectionPuzzle.isBalancedBrackets("((("));
        assertFalse(CollectionPuzzle.isBalancedBrackets(")"));
    }

    @Test
    void shouldEvictLeastRecentlyUsedEntry() {
        Map<String, Integer> cache = CollectionPuzzle.createLruCache(2);
        cache.put("A", 1);
        cache.put("B", 2);
        cache.get("A"); // A menjadi paling baru digunakan; B menjadi LRU!
        cache.put("C", 3); // B harus terhapus

        assertTrue(cache.containsKey("A"));
        assertFalse(cache.containsKey("B"));
        assertTrue(cache.containsKey("C"));
        assertEquals(2, cache.size());
    }
}
