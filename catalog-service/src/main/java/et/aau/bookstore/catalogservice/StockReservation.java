package et.aau.bookstore.catalogservice;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class StockReservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String orderNumber;
    private boolean released;
    @ElementCollection
    private List<ReservationItem> items = new ArrayList<>();

    protected StockReservation() {}
    public StockReservation(String orderNumber) { this.orderNumber = orderNumber; }

    public List<ReservationItem> getItems() { return items; }
    public boolean isReleased() { return released; }
    public void markReleased() { released = true; }
}
