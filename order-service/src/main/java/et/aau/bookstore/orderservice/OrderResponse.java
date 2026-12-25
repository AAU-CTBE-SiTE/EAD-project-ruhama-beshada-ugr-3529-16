package et.aau.bookstore.orderservice;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(String orderNumber, Long userId, OrderStatus status, BigDecimal total,
                            String address, Instant createdAt, List<Item> items) {
    public record Item(Long bookId, String title, BigDecimal unitPrice, int quantity) {}

    static OrderResponse from(Order o) {
        return new OrderResponse(o.getOrderNumber(), o.getUserId(), o.getStatus(), o.getTotal(),
                o.getAddress(), o.getCreatedAt(), o.getItems().stream()
                .map(i -> new Item(i.getBookId(), i.getTitle(), i.getUnitPrice(), i.getQuantity())).toList());
    }
}
