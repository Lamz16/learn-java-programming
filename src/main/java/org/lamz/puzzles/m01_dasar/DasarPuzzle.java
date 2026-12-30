package org.lamz.puzzles.m01_dasar;

import java.util.Objects;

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
        String label = switch (statusCode / 100){
            case 2 -> "SUCCESS";
            case 4 -> "CLIENT_ERROR";
            case 5 -> "SERVER_ERROR";
            default -> "OTHER";
        };
        return label;
    }

    /**
     * Bandingkan dua wrapper Integer secara aman (null-safe, bebas jebakan caching -128..127!).
     */
    public static boolean areSameIntegerValue(Integer a, Integer b) {
      return Objects.equals(a, b);
    }

    /**
     * Jumlahkan semua angka dengan aman terhadap integer overflow.
     * Jika hasil melebihi batas {@code int}, lempar {@link ArithmeticException}.
     * Tip: gunakan {@code Math.addExact(int, int)}.
     */
    public static int safeSum(int... numbers) {
        int sum = 0;
        for (int number : numbers) {
            sum = Math.addExact(sum, number);
        }
        return sum;
    }

    /**
     * Cek apakah string adalah palindrome (abaikan spasi dan huruf besar/kecil).
     * Jika {@code text} null atau blank, kembalikan {@code false}.
     */
    public static boolean isPalindrome(String text) {
        if(text == null || text.isBlank()){
            return false;
        }

        String cleanText = text.replace(" ", "").toLowerCase();
        String reversed = new StringBuilder(cleanText).reverse().toString();

        if(reversed.equals(cleanText)){
            return true;
        }else {
            return false;
        }

    }

    /**
     * Hitung faktorial n (n >= 0) secara rekursif atau iteratif.
     * Jika n < 0, lempar {@link IllegalArgumentException}.
     */
    public static long factorial(int n) {
        if (n < 0) {
            throw new IllegalArgumentException();
        }

        if (n <=1 ){
            return 1L;
        }

        return n * factorial(n-1);
    }
}
