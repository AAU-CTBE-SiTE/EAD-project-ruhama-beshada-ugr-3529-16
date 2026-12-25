package et.aau.bookstore.orderservice;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final CatalogClient catalog;

    public OrderService(OrderRepository orders, CatalogClient catalog) {
        this.orders = orders;
        this.catalog = catalog;
    }

    // Not one transaction: the catalog call is remote, so a failed save is undone by releasing the stock.
    public OrderResponse create(Long userId, OrderRequest request) {
        String number = "ORD-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase();
        var reserved = catalog.reserve(number, request.items());
        try {
            var order = new Order(number, userId, request.address());
            reserved.forEach(i -> order.addItem(i.bookId(), i.title(), i.unitPrice(), i.quantity()));
            return OrderResponse.from(orders.save(order));
        } catch (RuntimeException e) {
            catalog.release(number);
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> list(Long userId, boolean admin, OrderStatus status, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by("createdAt").descending());
        Page<Order> result;
        if (admin) {
            result = status == null ? orders.findAll(pageable) : orders.findByStatus(status, pageable);
        } else {
            result = status == null ? orders.findByUserId(userId, pageable)
                    : orders.findByUserIdAndStatus(userId, status, pageable);
        }
        return new PageResponse<>(result.getContent().stream().map(OrderResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public OrderResponse get(String number, Long userId, boolean admin) {
        return OrderResponse.from(find(number, userId, admin));
    }

    @Transactional
    public OrderResponse changeStatus(String number, OrderStatus next) {
        Order order = find(number, null, true);
        order.moveTo(next);
        if (next == OrderStatus.CANCELLED) {
            orders.flush();
            catalog.release(number);
        }
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse cancel(String number, Long userId, boolean admin) {
        Order order = find(number, userId, admin);
        if (!admin && order.getStatus() != OrderStatus.PENDING) {
            throw new ConflictException("You can only cancel a pending order");
        }
        order.moveTo(OrderStatus.CANCELLED);
        orders.flush();
        catalog.release(number);
        return OrderResponse.from(order);
    }

    private Order find(String number, Long userId, boolean admin) {
        return orders.findByOrderNumber(number)
                .filter(o -> admin || o.getUserId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Order not found: " + number));
    }
}
