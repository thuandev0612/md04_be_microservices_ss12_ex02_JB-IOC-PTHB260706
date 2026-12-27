# Bài 2 Session 12 – Xử lý đơn hàng bất đồng bộ với Kafka

[Order Service](order-service/src/main/java/com/example/order/OrderController.java) lưu đơn vào PostgreSQL rồi gửi [OrderCreatedEvent](shared/src/main/java/com/example/event/OrderCreatedEvent.java) dạng JSON lên topic `order-events`. API trả HTTP 201 khi Kafka xác nhận đã nhận sự kiện. Hai nhóm dưới đây đọc cùng sự kiện và xử lý độc lập.

| Service | Group ID | Công việc |
| --- | --- | --- |
| [Email Service](email-service/src/main/java/com/example/email/EmailConsumer.java) | `email-order-group` | Gửi thư xác nhận đến hộp thư thử nghiệm GreenMail trên máy. |
| [Inventory Service](inventory-service/src/main/java/com/example/inventory/InventoryConsumer.java) | `inventory-order-group` | Trừ kho và ghi mã đơn vào `processed_orders` trong cùng giao dịch để tránh trừ hai lần. |

## Cách chạy

1. Trên máy đã làm các bài trước, chạy `.\start-local.ps1`. Nếu chạy ở máy khác, chuẩn bị Kafka trên cổng 9092, tạo hai database PostgreSQL `order_db` và `inventory_db`, rồi sửa kết nối trong [cấu hình đơn hàng](order-service/src/main/resources/application.properties) và [cấu hình kho](inventory-service/src/main/resources/application.properties).
2. Mở project Gradle với JDK 21. Chạy `OrderApplication` (8085) để tạo topic, sau đó chạy `EmailApplication` (8086) và `InventoryApplication` (8087). Hộp thư SMTP thử nghiệm dùng cổng 1025.
3. Hai file [SQL đơn hàng](order-service/src/main/resources/schema.sql) và [SQL kho](inventory-service/src/main/resources/schema.sql) tự chạy khi khởi động.

## Thử đặt hàng

Gửi `POST http://127.0.0.1:8085/api/v1/orders` bằng Postman với Body dạng JSON.

```json
{
  "productId": 1,
  "quantity": 2,
  "email": "khach@example.test"
}
```

Đối chiếu `orderId` trong phản hồi với [hộp thư cục bộ](http://127.0.0.1:8086/api/v1/emails) và log Inventory Service. Hộp thư chỉ lưu trong bộ nhớ khi Email Service chạy. Thư không được chuyển ra Internet.

## Kết quả chạy thử

Khi hai consumer chưa chạy, API đã trả HTTP 201 cho đơn `0666fe22-a5fe-441c-9275-bd37b9278349`. Sau khi bật hai consumer, hộp thư nhận đúng mã đơn và tồn kho sản phẩm 1 giảm từ 100 xuống 98. Cả hai nhóm đã đọc hết sự kiện trên topic.
