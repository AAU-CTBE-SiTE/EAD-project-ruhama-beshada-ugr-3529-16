package et.aau.bookstore.aiservice;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;

public class AdminTools {
    private final ServiceClient client;
    private final String token;
    private final List<String> used;

    AdminTools(ServiceClient client, String token, List<String> used) {
        this.client = client;
        this.token = token;
        this.used = used;
    }

    @Tool(description = "List books that are low in stock (fewer than 5 copies). For administrators.")
    public Object getLowStock() {
        used.add("getLowStock()");
        var page = client.get("catalog-service", "/api/books?size=50", token);
        List<?> items = (List<?>) page.get("items");
        return items.stream()
                .filter(b -> ((Number) ((Map<?, ?>) b).get("stock")).intValue() < 5)
                .toList();
    }
}
