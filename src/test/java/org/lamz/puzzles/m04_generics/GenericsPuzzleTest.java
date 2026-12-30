package org.lamz.puzzles.m04_generics;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericsPuzzleTest {

    @Test
    void shouldMapApiResult() {
        var ok = GenericsPuzzle.ApiResult.ok("42").map(Integer::parseInt);
        assertTrue(ok.success());
        assertEquals(42, ok.data());

        var fail = GenericsPuzzle.ApiResult.<String>fail("NOT_FOUND").map(Integer::parseInt);
        assertFalse(fail.success());
        assertEquals("NOT_FOUND", fail.errorMessage());
    }

    @Test
    void shouldSumCovariantNumberLists() {
        assertEquals(6.0, GenericsPuzzle.sumNumbers(List.of(1, 2, 3)), 0.0001);
        assertEquals(3.5, GenericsPuzzle.sumNumbers(List.of(new BigDecimal("1.25"), new BigDecimal("2.25"))), 0.0001);
    }

    @Test
    void shouldCopyUsingPecs() {
        List<Integer> ints = List.of(10, 20, 30);
        List<Number> numbers = new ArrayList<>();
        GenericsPuzzle.copyAll(ints, numbers);
        assertEquals(List.of(10, 20, 30), numbers);
    }

    @Test
    void shouldFindMaxWithBoundedType() {
        assertEquals(Optional.of(99), GenericsPuzzle.findMax(List.of(12, 99, 34)));
        assertEquals(Optional.of("zebra"), GenericsPuzzle.findMax(List.of("apel", "zebra", "mangga")));
        assertEquals(Optional.empty(), GenericsPuzzle.findMax(List.<Integer>of()));
    }
}
