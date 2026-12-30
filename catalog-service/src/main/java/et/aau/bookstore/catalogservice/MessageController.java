package et.aau.bookstore.catalogservice;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RefreshScope
@RestController
public class MessageController {
    @Value("${bookstore.message:none}")
    private String message;

    @GetMapping("/api/books/message")
    public Map<String, String> message() { return Map.of("message", message); }
}
