package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CatalogTest {
    @Test
    void usesServerPricesForOrderLines() {
        var order = Catalog.order(Map.of("tomato", 2, "potato", 1));
        assertEquals(110, order.stream().mapToInt(Catalog.Line::subtotal).sum());
    }

    @Test
    void rejectsUnknownProductsAndOutOfRangeQuantities() {
        assertThrows(IllegalArgumentException.class, () -> Catalog.order(Map.of("unknown", 1)));
        assertThrows(IllegalArgumentException.class, () -> Catalog.order(Map.of("tomato", 21)));
    }
}
