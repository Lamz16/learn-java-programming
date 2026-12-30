package org.lamz.puzzles.m17_validation_http;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

/**
 * Modul 17 — Mini Jakarta Bean Validation Puzzle (memakai Reflection!).
 */
public final class MiniValidationPuzzle {

    private MiniValidationPuzzle() {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Required {
        String message() default "wajib diisi";
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface MinVal {
        long value();

        String message() default "terlalu kecil";
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface MaxLength {
        int value();

        String message() default "terlalu panjang";
    }

    public record ValidationError(String field, String message) {
    }

    /**
     * Periksa seluruh field pada {@code target} memakai Reflection:
     * <ul>
     *   <li>{@link Required}: error jika nilai {@code null} atau (jika String) {@code isBlank()}.</li>
     *   <li>{@link MinVal}: jika nilai adalah {@link Number}, error jika {@code longValue() < min}.</li>
     *   <li>{@link MaxLength}: jika nilai adalah {@link String}, error jika {@code length() > max}.</li>
     * </ul>
     * Kembalikan semua pelanggaran (tidak berhenti di error pertama!).
     */
    public static List<ValidationError> validate(Object target) {
        throw new UnsupportedOperationException("TODO: implement validate");
    }
}
