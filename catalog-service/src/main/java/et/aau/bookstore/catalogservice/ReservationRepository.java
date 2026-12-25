package et.aau.bookstore.catalogservice;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<StockReservation, Long> {
    Optional<StockReservation> findByOrderNumber(String orderNumber);
}
