package et.aau.bookstore.aiservice;
import java.util.List;
import java.util.Map;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class StoreTools {
    private final ServiceClient client;
    private final String token;
    private final List<String> used;
    private final List<Object> orders;

    StoreTools(ServiceClient client, String token, List<String> used, List<Object> orders) {
        this.client = client;
        this.token = token;
        this.used = used;
        this.orders = orders;
    }

    @Tool(description = "Search books by words in the title. Use an empty query to list books. Returns price in ETB and stock.")
    public Object searchBooks(@ToolParam(description = "words from the title", required = false) String query) {
        used.add("searchBooks(" + (query == null ? "" : query) + ")");
        return client.get("catalog-service", "/api/books?size=10&q={q}", token, query == null ? "" : query);
    }

    @Tool(description = "List the orders visible to the current user, newest first, with status, items and total in ETB.")
    public Object getMyOrders() {
        used.add("getMyOrders()");
        var page = client.get("order-service", "/api/orders?size=10", token);
        if (page.get("items") instanceof List<?> items) orders.addAll(items);
        return page;
    }

    @Tool(description = "Get one order by its order number, for example ORD-1A2B3C4D-5E6F.")
    public Object getOrderDetails(@ToolParam(description = "the order number") String orderNumber) {
        used.add("getOrderDetails(" + orderNumber + ")");
        try {
            Map<String, Object> order = client.get("order-service", "/api/orders/{n}", token, orderNumber);
            orders.add(order);
            return order;
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            return "No such order for this user";
        }
    }
}
