package org.lamz.puzzles.m07_stream;

import org.junit.jupiter.api.Test;
import org.lamz.puzzles.m07_stream.StreamPuzzle.Order;
import org.lamz.puzzles.m07_stream.StreamPuzzle.OrderItem;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StreamPuzzleTest {

    private static final List<Order> SAMPLE_ORDERS = List.of(
        new Order("O1", "PAID", List.of(
            new OrderItem("SKU-B", "BOOK", 2, new BigDecimal("50000")),
            new OrderItem("SKU-E1", "ELECTRONIC", 1, new BigDecimal("500000"))
        )),
        new Order("O2", "CANCELLED", List.of(
            new OrderItem("SKU-X", "ELECTRONIC", 10, new BigDecimal("1000000"))
        )),
        new Order("O3", "PAID", List.of(
            new OrderItem("SKU-A", "BOOK", 1, new BigDecimal("50000")),
            new OrderItem("SKU-F", "FOOD", 5, new BigDecimal("20000")),
            new OrderItem("SKU-B", "BOOK", 1, new BigDecimal("50000"))
        ))
    );

    @Test
    void shouldCalculateTotalPaidRevenue() {
        assertEquals(0, new BigDecimal("800000").compareTo(StreamPuzzle.totalPaidRevenue(SAMPLE_ORDERS)));
    }

    @Test
    void shouldGroupPaidQuantityByCategory() {
        Map<String, Integer> qty = StreamPuzzle.paidQuantityByCategory(SAMPLE_ORDERS);
        assertEquals(4, qty.get("BOOK"));
        assertEquals(1, qty.get("ELECTRONIC"));
        assertEquals(5, qty.get("FOOD"));
    }

    @Test
    void shouldReturnDistinctSortedPaidSkus() {
        assertEquals(List.of("SKU-A", "SKU-B", "SKU-E1", "SKU-F"),
            StreamPuzzle.distinctPaidSkusSorted(SAMPLE_ORDERS));
    }

    @Test
    void shouldReturnTopCategoriesByRevenue() {
        assertEquals(List.of("ELECTRONIC", "BOOK"),
            StreamPuzzle.topCategoriesByRevenue(SAMPLE_ORDERS, 2));
    }
}
