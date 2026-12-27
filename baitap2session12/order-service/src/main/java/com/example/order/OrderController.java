package com.example.order;

import com.example.event.OrderCreatedEvent;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderController {
    private final JdbcTemplate jdbc;
    private final KafkaTemplate<String, OrderCreatedEvent> kafka;

    public OrderController(JdbcTemplate jdbc, KafkaTemplate<String, OrderCreatedEvent> kafka) {
        this.jdbc = jdbc;
        this.kafka = kafka;
    }

    public record OrderRequest(@NotNull @Positive Long productId, @Positive int quantity,
                               @NotBlank @Email @Size(max = 255) String email) {}

    @PostMapping("/api/v1/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderCreatedEvent createOrder(@Valid @RequestBody OrderRequest request) {
        UUID orderId = UUID.randomUUID();
        jdbc.update("INSERT INTO orders (order_id, product_id, quantity, email) VALUES (?, ?, ?, ?)",
                orderId, request.productId(), request.quantity(), request.email());

        OrderCreatedEvent event = new OrderCreatedEvent(orderId, request.productId(),
                request.quantity(), request.email());
        // Chỉ chờ Kafka xác nhận đã nhận tin. Hai consumer xử lý độc lập.
        kafka.send("order-events", orderId.toString(), event).join();
        return event;
    }
}
