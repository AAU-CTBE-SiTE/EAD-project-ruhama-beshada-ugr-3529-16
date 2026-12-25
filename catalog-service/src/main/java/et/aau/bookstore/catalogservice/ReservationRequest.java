package et.aau.bookstore.catalogservice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record ReservationRequest(@NotBlank String orderNumber, @NotEmpty List<@Valid Line> items) {
    public record Line(@NotNull Long bookId, @Min(1) int quantity) {}
}
