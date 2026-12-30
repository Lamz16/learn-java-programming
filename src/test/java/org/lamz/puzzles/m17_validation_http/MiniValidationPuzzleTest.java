package org.lamz.puzzles.m17_validation_http;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m17_validation_http.MiniValidationPuzzle.MaxLength;
import org.lamz.puzzles.m17_validation_http.MiniValidationPuzzle.MinVal;
import org.lamz.puzzles.m17_validation_http.MiniValidationPuzzle.Required;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiniValidationPuzzleTest {

    public record RegisterDto(
        @Required(message = "username wajib") @MaxLength(value = 10, message = "max 10 char") String username,
        @MinVal(value = 18, message = "minimal 18 tahun") int age
    ) {
    }

    @Test
    void shouldPassForValidDto() {
        var dto = new RegisterDto("andika", 24);
        assertTrue(MiniValidationPuzzle.validate(dto).isEmpty());
    }

    @Test
    void shouldCollectAllViolations() {
        var invalid = new RegisterDto("   ", 15);
        List<MiniValidationPuzzle.ValidationError> errors = MiniValidationPuzzle.validate(invalid);
        assertEquals(2, errors.size());

        var tooLong = new RegisterDto("superlongusername", 20);
        var errors2 = MiniValidationPuzzle.validate(tooLong);
        assertEquals(1, errors2.size());
        assertEquals("username", errors2.getFirst().field());
    }
}
