package et.aau.bookstore.orderservice;
import java.math.BigDecimal;
public record ReservedItem(Long bookId, String title, BigDecimal unitPrice, int quantity) {}
