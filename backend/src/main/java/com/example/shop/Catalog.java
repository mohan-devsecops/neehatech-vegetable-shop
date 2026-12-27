//Adding new comment to check github webook
package com.example.shop;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class Catalog {
    record Product(String id, String name, String icon, String color, int price) {}
    record Line(String productId, String name, int unitPrice, int quantity, int subtotal) {}

    static final List<Product> PRODUCTS = List.of(
            new Product("tomato", "Tomato", "🍅", "rose", 40),
            new Product("potato", "Potato", "🥔", "sand", 30),
            new Product("carrot", "Carrot", "🥕", "peach", 60),
            new Product("onion", "Onion", "🧅", "lilac", 35),
            new Product("cucumber", "Cucumber", "🥒", "mint", 45),
            new Product("broccoli", "Broccoli", "🥦", "leaf", 90)
    );
    private static final Set<String> PRODUCT_IDS = PRODUCTS.stream()
            .map(Product::id).collect(Collectors.toUnmodifiableSet());

    private Catalog() {}

    static List<Line> order(Map<String, Integer> quantities) {
        if (!PRODUCT_IDS.containsAll(quantities.keySet())) {
            throw new IllegalArgumentException("Unknown vegetable.");
        }
        for (Integer quantity : quantities.values()) {
            if (quantity == null || quantity < 1 || quantity > 20) {
                throw new IllegalArgumentException("Choose 1 to 20 kg per vegetable.");
            }
        }
        return PRODUCTS.stream()
                .filter(product -> quantities.containsKey(product.id()))
                .map(product -> line(product, quantities.get(product.id())))
                .toList();
    }

    private static Line line(Product product, int quantity) {
        return new Line(product.id(), product.name(), product.price(), quantity, product.price() * quantity);
    }
}
