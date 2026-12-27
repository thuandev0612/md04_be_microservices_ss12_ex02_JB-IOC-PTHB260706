package com.example.event;

import java.util.UUID;

public record OrderCreatedEvent(UUID orderId, Long productId, int quantity, String email) {
}
