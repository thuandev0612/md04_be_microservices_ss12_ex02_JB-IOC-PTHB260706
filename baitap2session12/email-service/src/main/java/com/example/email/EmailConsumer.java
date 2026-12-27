package com.example.email;

import com.example.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmailConsumer.class);
    private final JavaMailSender sender;

    public EmailConsumer(JavaMailSender sender) {
        this.sender = sender;
    }

    @KafkaListener(topics = "order-events")
    public void receive(OrderCreatedEvent event) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom("shop@example.test");
        mail.setTo(event.email());
        mail.setSubject("Đã tiếp nhận đơn hàng " + event.orderId());
        mail.setText("Cửa hàng đã nhận đơn " + event.orderId() + " gồm " + event.quantity()
                + " sản phẩm mã " + event.productId() + ". Cảm ơn bạn đã đặt hàng!");
        sender.send(mail);
        log.info("Đã gửi email xác nhận đơn {}", event.orderId());
    }
}
