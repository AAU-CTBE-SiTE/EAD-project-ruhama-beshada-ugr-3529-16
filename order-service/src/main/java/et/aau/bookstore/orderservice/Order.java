package et.aau.bookstore.orderservice;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String orderNumber;
    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false)
    private String address;
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;
    private BigDecimal total = BigDecimal.ZERO;
    private Instant createdAt = Instant.now();
    @Version
    private Long version;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected Order() {}
    public Order(String orderNumber, Long userId, String address) {
        this.orderNumber = orderNumber;
        this.userId = userId;
        this.address = address;
    }

    public void addItem(Long bookId, String title, BigDecimal unitPrice, int quantity) {
        items.add(new OrderItem(this, bookId, title, unitPrice, quantity));
        total = total.add(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    public void moveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) throw new ConflictException("Cannot change " + status + " to " + next);
        status = next;
    }

    public String getOrderNumber() { return orderNumber; }
    public Long getUserId() { return userId; }
    public String getAddress() { return address; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public Instant getCreatedAt() { return createdAt; }
    public List<OrderItem> getItems() { return items; }
}
