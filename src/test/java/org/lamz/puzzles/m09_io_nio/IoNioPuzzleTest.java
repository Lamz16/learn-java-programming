package org.lamz.puzzles.m09_io_nio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IoNioPuzzleTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldPreventPathTraversal() {
        Path base = tempDir.resolve("uploads");
        Path safe = IoNioPuzzle.resolveSafePath(base, "avatars/me.png");
        assertTrue(safe.startsWith(base.toAbsolutePath().normalize()));

        assertThrows(SecurityException.class, () -> IoNioPuzzle.resolveSafePath(base, "../secret.env"));
        assertThrows(SecurityException.class, () -> IoNioPuzzle.resolveSafePath(base, "a/../../etc/passwd"));
    }

    @Test
    void shouldReadCsvStreaming() throws IOException {
        Path csv = tempDir.resolve("users.csv");
        Files.writeString(csv, """
            id,name,email
            1,Budi,budi@example.com

            2,Siti,siti@example.com
            """, StandardCharsets.UTF_8);

        List<IoNioPuzzle.CsvUser> users = IoNioPuzzle.readUsersCsv(csv);
        assertEquals(2, users.size());
        assertEquals(new IoNioPuzzle.CsvUser("1", "Budi", "budi@example.com"), users.getFirst());
    }

    @Test
    void shouldWriteFileCreatingMissingParentDirs() throws IOException {
        Path nested = tempDir.resolve("a/b/c/note.txt");
        IoNioPuzzle.writeUtf8CreatingParents(nested, "halo dunia");
        assertEquals("halo dunia", Files.readString(nested, StandardCharsets.UTF_8));
    }
}
