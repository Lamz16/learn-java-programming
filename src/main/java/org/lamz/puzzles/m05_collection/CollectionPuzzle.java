package org.lamz.puzzles.m05_collection;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Modul 05 — Java Collection Puzzle.
 */
public final class CollectionPuzzle {

    private CollectionPuzzle() {
    }

    /**
     * Hapus duplikat sambil mempertahankan urutan kemunculan pertama.
     * Kembalikan unmodifiable list.
     */
    public static <T> List<T> deduplicatePreserveOrder(List<T> items) {
        throw new UnsupportedOperationException("TODO: implement deduplicatePreserveOrder");
    }

    /**
     * Hitung frekuensi setiap kata (case-insensitive, abaikan blank).
     * Tip: gunakan {@code map.merge(key, 1, Integer::sum)}.
     */
    public static Map<String, Integer> countWordFrequency(List<String> words) {
        throw new UnsupportedOperationException("TODO: implement countWordFrequency");
    }

    /**
     * Cek apakah tanda kurung '()', '{}', '[]' seimbang & valid menggunakan {@code ArrayDeque}.
     * Contoh: "{[()]}" -> true, "{[(])}" -> false.
     */
    public static boolean isBalancedBrackets(String expression) {
        throw new UnsupportedOperationException("TODO: implement isBalancedBrackets");
    }

    /**
     * Buat LRU (Least Recently Used) Cache sederhana memakai {@link LinkedHashMap}
     * dengan {@code accessOrder = true} dan override {@code removeEldestEntry}.
     */
    public static <K, V> Map<K, V> createLruCache(int maxCapacity) {
        throw new UnsupportedOperationException("TODO: implement createLruCache");
    }
}
