package et.aau.bookstore.orderservice;
import jakarta.validation.constraints.NotNull;
public record StatusRequest(@NotNull OrderStatus status) {}
