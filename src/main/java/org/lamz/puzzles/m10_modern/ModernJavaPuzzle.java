package org.lamz.puzzles.m10_modern;

import java.time.Instant;
import java.util.List;

/**
 * Modul 10 — Modern Java (17–21): Record, Sealed Interface & Pattern Matching Puzzle.
 */
public final class ModernJavaPuzzle {

    private ModernJavaPuzzle() {
    }

    /**
     * TODO: Tambahkan compact constructor agar {@code tags} selalu defensive-copy ({@code List.copyOf})
     * dan tidak null!
     */
    public record Article(String title, List<String> tags) {
    }

    /** Sum type tertutup (Algebraic Data Type) untuk hasil pembayaran. */
    public sealed interface PaymentResult
        permits PaymentResult.Success, PaymentResult.Pending, PaymentResult.Failed {

        record Success(String txId, Instant paidAt) implements PaymentResult {
        }

        record Pending(String paymentCode) implements PaymentResult {
        }

        record Failed(String reason, boolean retryable) implements PaymentResult {
        }
    }

    /**
     * Gunakan exhaustive {@code switch} expression dengan Record Pattern & {@code when} guard (Java 21)
     * TANPA cabang {@code default}:
     * <ul>
     *   <li>Success -> "PAID:" + txId</li>
     *   <li>Pending -> "WAITING:" + paymentCode</li>
     *   <li>Failed (retryable == true) -> "RETRY:" + reason</li>
     *   <li>Failed (retryable == false) -> "FAILED:" + reason</li>
     * </ul>
     */
    public static String describe(PaymentResult result) {
        throw new UnsupportedOperationException("TODO: implement describe with pattern matching switch");
    }

    /**
     * Kembalikan {@code true} hanya jika {@code result} adalah {@link PaymentResult.Failed}
     * dengan {@code retryable == true}. Gunakan {@code instanceof} record pattern!
     */
    public static boolean shouldRetry(PaymentResult result) {
        throw new UnsupportedOperationException("TODO: implement shouldRetry");
    }
}
