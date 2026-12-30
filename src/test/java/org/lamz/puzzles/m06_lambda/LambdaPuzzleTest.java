package org.lamz.puzzles.m06_lambda;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LambdaPuzzleTest {

    @Test
    void shouldCombinePredicatesWithAnd() {
        Predicate<String> combined = LambdaPuzzle.allOf(List.of(
            s -> s != null && !s.isBlank(),
            s -> s.length() >= 4,
            s -> s.startsWith("ID_")
        ));
        assertTrue(combined.test("ID_123"));
        assertFalse(combined.test("ID_"));
        assertFalse(combined.test("XX_123"));
        assertTrue(LambdaPuzzle.<String>allOf(List.of()).test("apa saja"));
    }

    @Test
    void shouldComposePipelineInOrder() {
        Function<String, String> normalize = LambdaPuzzle.composePipeline(List.of(
            String::strip,
            String::toLowerCase,
            s -> s.replace(" ", "-")
        ));
        assertEquals("spring-boot-java", normalize.apply("  Spring Boot Java  "));
    }

    @Test
    void shouldRetryUntilSuccessOrRethrow() {
        var attempts = new AtomicInteger(0);
        String result = LambdaPuzzle.retry(3, () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new IllegalStateException("transient error");
            }
            return "OK";
        });
        assertEquals("OK", result);
        assertEquals(3, attempts.get());

        assertThrows(IllegalStateException.class, () -> LambdaPuzzle.retry(2, () -> {
            throw new IllegalStateException("permanent error");
        }));
    }
}
