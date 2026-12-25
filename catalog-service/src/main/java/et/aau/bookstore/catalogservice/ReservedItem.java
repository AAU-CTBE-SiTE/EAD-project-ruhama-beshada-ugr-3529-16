package et.aau.bookstore.catalogservice;
import java.math.BigDecimal;
public record ReservedItem(Long bookId, String title, BigDecimal unitPrice, int quantity) {}
