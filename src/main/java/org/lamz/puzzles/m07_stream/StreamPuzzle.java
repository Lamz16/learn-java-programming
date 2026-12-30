package org.lamz.puzzles.m07_stream;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Modul 07 — Java Stream API Puzzle (studi kasus aggregasi e-commerce).
 */
public final class StreamPuzzle {

    private StreamPuzzle() {
    }

    public record OrderItem(String sku, String category, int qty, BigDecimal unitPrice) {
        public BigDecimal subtotal() {
            return unitPrice.multiply(BigDecimal.valueOf(qty));
        }
    }

    public record Order(String orderId, String status, List<OrderItem> items) {
    }

    /**
     * Hitung total revenue dari seluruh order berstatus "PAID".
     */
    public static BigDecimal totalPaidRevenue(List<Order> orders) {
        throw new UnsupportedOperationException("TODO: implement totalPaidRevenue");
    }

    /**
     * Kelompokkan total kuantitas terjual per kategori dari order berstatus "PAID".
     * Tip: gunakan {@code flatMap} + {@code Collectors.groupingBy(..., Collectors.summingInt(...))}.
     */
    public static Map<String, Integer> paidQuantityByCategory(List<Order> orders) {
        throw new UnsupportedOperationException("TODO: implement paidQuantityByCategory");
    }

    /**
     * Kembalikan daftar SKU unik dari seluruh order berstatus "PAID", terurut alfabetis (ascending).
     */
    public static List<String> distinctPaidSkusSorted(List<Order> orders) {
        throw new UnsupportedOperationException("TODO: implement distinctPaidSkusSorted");
    }

    /**
     * Kembalikan Top-N kategori berdasarkan total revenue (BigDecimal) menurun dari order "PAID".
     */
    public static List<String> topCategoriesByRevenue(List<Order> orders, int limit) {
        throw new UnsupportedOperationException("TODO: implement topCategoriesByRevenue");
    }
}
