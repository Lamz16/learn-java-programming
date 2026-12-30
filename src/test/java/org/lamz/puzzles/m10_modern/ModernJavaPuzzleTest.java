package org.lamz.puzzles.m10_modern;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m10_modern.ModernJavaPuzzle.PaymentResult;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModernJavaPuzzleTest {

    @Test
    void shouldDefensivelyCopyTagsInRecord() {
        List<String> mutable = new ArrayList<>(List.of("java", "spring"));
        var article = new ModernJavaPuzzle.Article("Clean Code", mutable);
        mutable.add("hacked");

        assertEquals(List.of("java", "spring"), article.tags());
        assertThrows(UnsupportedOperationException.class, () -> article.tags().add("x"));
    }

    @Test
    void shouldDescribeSealedPaymentResultExhaustively() {
        assertEquals("PAID:TX-1",
            ModernJavaPuzzle.describe(new PaymentResult.Success("TX-1", Instant.EPOCH)));
        assertEquals("WAITING:QR-9",
            ModernJavaPuzzle.describe(new PaymentResult.Pending("QR-9")));
        assertEquals("RETRY:TIMEOUT",
            ModernJavaPuzzle.describe(new PaymentResult.Failed("TIMEOUT", true)));
        assertEquals("FAILED:CARD_DECLINED",
            ModernJavaPuzzle.describe(new PaymentResult.Failed("CARD_DECLINED", false)));
    }

    @Test
    void shouldDetectRetryableFailure() {
        assertTrue(ModernJavaPuzzle.shouldRetry(new PaymentResult.Failed("TIMEOUT", true)));
        assertFalse(ModernJavaPuzzle.shouldRetry(new PaymentResult.Failed("INVALID", false)));
        assertFalse(ModernJavaPuzzle.shouldRetry(new PaymentResult.Pending("QR-1")));
    }
}
