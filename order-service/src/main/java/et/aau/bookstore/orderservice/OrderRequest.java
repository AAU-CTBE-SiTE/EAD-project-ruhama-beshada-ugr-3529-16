package et.aau.bookstore.orderservice;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(@NotBlank String address, @NotEmpty List<@Valid Line> items) {
    public record Line(@NotNull Long bookId, @Min(1) int quantity) {}
}
