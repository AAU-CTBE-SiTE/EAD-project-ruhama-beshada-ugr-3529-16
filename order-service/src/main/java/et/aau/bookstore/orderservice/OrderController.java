package et.aau.bookstore.orderservice;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody OrderRequest request) {
        var created = service.create(userId(jwt), request); org.slf4j.LoggerFactory.getLogger(OrderController.class).info("Order {} created", created.orderNumber()); return created;
    }

    @GetMapping
    public PageResponse<OrderResponse> list(@AuthenticationPrincipal Jwt jwt,
                                            @RequestParam(required = false) OrderStatus status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return service.list(userId(jwt), admin(jwt), status, page, size);
    }

    @GetMapping("/{number}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable String number) {
        return service.get(number, userId(jwt), admin(jwt));
    }

    @PatchMapping("/{number}/status")
    public OrderResponse status(@PathVariable String number, @Valid @RequestBody StatusRequest request) {
        return service.changeStatus(number, request.status());
    }

    @PostMapping("/{number}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable String number) {
        return service.cancel(number, userId(jwt), admin(jwt));
    }

    private static Long userId(Jwt jwt) { return Long.valueOf(jwt.getSubject()); }
    private static boolean admin(Jwt jwt) { return "ADMIN".equals(jwt.getClaimAsString("role")); }
}

