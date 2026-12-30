package org.lamz.puzzles.m09_io_nio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Modul 09 — Java IO & NIO Puzzle.
 */
public final class IoNioPuzzle {

    private IoNioPuzzle() {
    }

    public record CsvUser(String id, String name, String email) {
    }

    /**
     * Resolve nama file user di dalam {@code baseDir} secara aman terhadap Path Traversal.
     * Normalisasi kedua path; jika hasil keluar dari {@code baseDir} (mis. "../secret.env"),
     * lempar {@link SecurityException}.
     */
    public static Path resolveSafePath(Path baseDir, String userFileName) {
        throw new UnsupportedOperationException("TODO: implement resolveSafePath");
    }

    /**
     * Baca file CSV UTF-8 secara streaming memakai {@code try-with-resources} ({@code Files.lines}).
     * Lewati baris header pertama dan baris blank; parse kolom {@code id,name,email}.
     */
    public static List<CsvUser> readUsersCsv(Path csvPath) throws IOException {
        throw new UnsupportedOperationException("TODO: implement readUsersCsv");
    }

    /**
     * Tulis ringkasan teks ke {@code targetPath} dengan UTF-8; pastikan parent directory dibuat otomatis
     * jika belum ada.
     */
    public static void writeUtf8CreatingParents(Path targetPath, String content) throws IOException {
        throw new UnsupportedOperationException("TODO: implement writeUtf8CreatingParents");
    }
}
