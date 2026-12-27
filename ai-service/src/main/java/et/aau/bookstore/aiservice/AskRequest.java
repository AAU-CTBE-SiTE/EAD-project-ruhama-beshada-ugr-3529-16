package et.aau.bookstore.aiservice;
import jakarta.validation.constraints.*;
public record AskRequest(@NotBlank @Size(max = 500) String question) {}
