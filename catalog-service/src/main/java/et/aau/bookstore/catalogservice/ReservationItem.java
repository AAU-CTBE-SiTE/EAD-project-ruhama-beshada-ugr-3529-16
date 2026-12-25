package et.aau.bookstore.catalogservice;
import jakarta.persistence.Embeddable;

@Embeddable
public record ReservationItem(Long bookId, int quantity) {
}
