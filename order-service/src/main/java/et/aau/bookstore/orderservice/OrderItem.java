package et.aau.bookstore.orderservice;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class OrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;
    private Long bookId;
    private String title;
    private BigDecimal unitPrice;
    private int quantity;

    protected OrderItem() {}
    OrderItem(Order order, Long bookId, String title, BigDecimal unitPrice, int quantity) {
        this.order = order;
        this.bookId = bookId;
        this.title = title;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getBookId() { return bookId; }
    public String getTitle() { return title; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
