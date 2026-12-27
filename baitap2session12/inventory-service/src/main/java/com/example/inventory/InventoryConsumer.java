package com.example.inventory;

import com.example.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryConsumer {
    private static final Logger log = LoggerFactory.getLogger(InventoryConsumer.class);
    private final JdbcTemplate jdbc;

    public InventoryConsumer(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    @KafkaListener(topics = "order-events")
    public void receive(OrderCreatedEvent event) {
        int inserted = jdbc.update("INSERT INTO processed_orders (order_id) VALUES (?) ON CONFLICT DO NOTHING",
                event.orderId());
        if (inserted == 0) {
            return;
        }

        int rows = jdbc.update("UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?",
                event.quantity(), event.productId(), event.quantity());
        if (rows == 0) {
            throw new IllegalStateException("Không tìm thấy sản phẩm hoặc không đủ tồn kho cho đơn " + event.orderId());
        }
        log.info("Đơn {} đã trừ {} sản phẩm mã {}", event.orderId(), event.quantity(), event.productId());
    }
}
