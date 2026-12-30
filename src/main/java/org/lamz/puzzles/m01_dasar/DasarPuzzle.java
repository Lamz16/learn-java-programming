package org.lamz.puzzles.m01_dasar;

/**
 * Modul 01 — Java Dasar Puzzle.
 *
 * <p>Selesaikan setiap method bertanda TODO agar seluruh test di {@code DasarPuzzleTest} hijau.
 * Jalankan: {@code .\gradlew.bat test --tests "org.lamz.puzzles.m01_dasar.DasarPuzzleTest"}
 */
public final class DasarPuzzle {

    private DasarPuzzle() {
    }

    /**
     * Kembalikan label kategori HTTP status memakai modern {@code switch} expression:
     * <ul>
     *   <li>200..299 -> "SUCCESS"</li>
     *   <li>400..499 -> "CLIENT_ERROR"</li>
     *   <li>500..599 -> "SERVER_ERROR"</li>
     *   <li>selain itu -> "OTHER"</li>
     * </ul>
     */
    public static String classifyHttpStatus(int statusCode) {
        throw new UnsupportedOperationException("TODO: implement classifyHttpStatus");
    }

    /**
     * Bandingkan dua wrapper Integer secara aman (null-safe, bebas jebakan caching -128..127!).
     */
    public static boolean areSameIntegerValue(Integer a, Integer b) {
        throw new UnsupportedOperationException("TODO: implement areSameIntegerValue");
    }

    /**
     * Jumlahkan semua angka dengan aman terhadap integer overflow.
     * Jika hasil melebihi batas {@code int}, lempar {@link ArithmeticException}.
     * Tip: gunakan {@code Math.addExact(int, int)}.
     */
    public static int safeSum(int... numbers) {
        throw new UnsupportedOperationException("TODO: implement safeSum");
    }

    /**
     * Cek apakah string adalah palindrome (abaikan spasi dan huruf besar/kecil).
     * Jika {@code text} null atau blank, kembalikan {@code false}.
     */
    public static boolean isPalindrome(String text) {
        throw new UnsupportedOperationException("TODO: implement isPalindrome");
    }

    /**
     * Hitung faktorial n (n >= 0) secara rekursif atau iteratif.
     * Jika n < 0, lempar {@link IllegalArgumentException}.
     */
    public static long factorial(int n) {
        throw new UnsupportedOperationException("TODO: implement factorial");
    }
}
