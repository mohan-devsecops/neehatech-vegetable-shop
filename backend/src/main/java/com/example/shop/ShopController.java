package com.example.shop;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class ShopController {
    @Document("orders")
    record Order(@Id String id, Instant createdAt, List<Catalog.Line> lines, int total) {}

    record OrderInput(@NotEmpty @Size(max = 6) Map<String, Integer> quantities) {}

    private final MongoTemplate mongo;

    ShopController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @GetMapping("/products")
    List<Catalog.Product> products() {
        return Catalog.PRODUCTS;
    }

    @PostMapping("/orders")
    ResponseEntity<Order> createOrder(@Valid @RequestBody OrderInput input) {
        List<Catalog.Line> lines;
        try {
            lines = Catalog.order(input.quantities());
        } catch (IllegalArgumentException invalidOrder) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, invalidOrder.getMessage());
        }
        int total = lines.stream().mapToInt(Catalog.Line::subtotal).sum();
        Order order = mongo.insert(new Order(UUID.randomUUID().toString(), Instant.now(), lines, total));
        return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(order);
    }

    @GetMapping("/orders/{id}")
    Order getOrder(@PathVariable UUID id) {
        Order order = mongo.findById(id.toString(), Order.class);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found.");
        }
        return order;
    }
}
