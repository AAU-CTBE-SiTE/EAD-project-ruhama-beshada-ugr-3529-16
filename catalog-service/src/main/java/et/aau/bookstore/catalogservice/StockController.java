package et.aau.bookstore.catalogservice;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/stock/reservations")
public class StockController {
    private final StockService service;
    private final byte[] token;

    public StockController(StockService service, @Value("${app.internal.token}") String token) {
        this.service = service;
        this.token = token.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping
    public List<ReservedItem> reserve(@RequestHeader(value = "X-Internal-Token", defaultValue = "") String given,
                                      @Valid @RequestBody ReservationRequest request) {
        check(given);
        return service.reserve(request);
    }

    @DeleteMapping("/{orderNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@RequestHeader(value = "X-Internal-Token", defaultValue = "") String given,
                        @PathVariable String orderNumber) {
        check(given);
        service.release(orderNumber);
    }

    private void check(String given) {
        if (!MessageDigest.isEqual(token, given.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Internal endpoint");
        }
    }
}
