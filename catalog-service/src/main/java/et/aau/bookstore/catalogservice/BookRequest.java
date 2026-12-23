package et.aau.bookstore.catalogservice;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BookRequest(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotBlank String author,
        @NotNull @Positive BigDecimal price,
        @Min(0) int stock,
        @NotNull Long categoryId) {
}
