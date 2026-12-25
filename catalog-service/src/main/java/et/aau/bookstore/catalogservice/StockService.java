package et.aau.bookstore.catalogservice;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {
    private final BookRepository books;
    private final ReservationRepository reservations;

    public StockService(BookRepository books, ReservationRepository reservations) {
        this.books = books;
        this.reservations = reservations;
    }

    @Transactional
    public List<ReservedItem> reserve(ReservationRequest request) {
        if (reservations.findByOrderNumber(request.orderNumber()).isPresent()) {
            throw new ConflictException("Stock was already handled for this order");
        }
        var reservation = new StockReservation(request.orderNumber());
        var result = new ArrayList<ReservedItem>();
        for (var line : request.items()) {
            Book book = books.findById(line.bookId())
                    .orElseThrow(() -> new NotFoundException("Book not found: " + line.bookId()));
            book.reserve(line.quantity());
            reservation.getItems().add(new ReservationItem(book.getId(), line.quantity()));
            result.add(new ReservedItem(book.getId(), book.getTitle(), book.getPrice(), line.quantity()));
        }
        reservations.save(reservation);
        return result;
    }

    @Transactional
    public void release(String orderNumber) {
        var reservation = reservations.findByOrderNumber(orderNumber)
                .orElseGet(() -> reservations.save(new StockReservation(orderNumber)));
        if (reservation.isReleased()) return;
        for (var item : reservation.getItems()) {
            books.findById(item.bookId()).ifPresent(b -> b.release(item.quantity()));
        }
        reservation.markReleased();
    }
}
