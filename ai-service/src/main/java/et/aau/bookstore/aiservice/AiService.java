package et.aau.bookstore.aiservice;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    private static final String RULES = """
            You are the assistant of an online bookstore. Prices are in ETB.
            Always call a tool to get facts about books, stock or orders. Never invent data.
            If the tools return nothing, say so. Answer briefly.
            """;

    private final ChatClient chat;
    private final ServiceClient client;
    private final long timeoutSeconds;
    private final ExecutorService executor = io.micrometer.context.ContextExecutorService.wrap(Executors.newVirtualThreadPerTaskExecutor(), io.micrometer.context.ContextSnapshotFactory.builder().build()::captureAll);

    public AiService(ChatClient.Builder builder, ServiceClient client,
                     @Value("${app.ai.timeout-seconds:150}") long timeoutSeconds) {
        this.chat = builder.build();
        this.client = client;
        this.timeoutSeconds = timeoutSeconds;
    }

    public AskResponse ask(String question, String token, boolean admin) {
        List<String> used = new CopyOnWriteArrayList<>();
        List<Object> orders = new CopyOnWriteArrayList<>();
        var tools = new ArrayList<Object>();
        tools.add(new StoreTools(client, token, used, orders));
        if (admin) tools.add(new AdminTools(client, token, used));

        var task = executor.submit(() -> chat.prompt()
                .system(RULES)
                .user(question)
                .tools(tools.toArray())
                .call()
                .content());
        try {
            return new AskResponse(task.get(timeoutSeconds, TimeUnit.SECONDS), used, orders);
        } catch (TimeoutException e) {
            task.cancel(true);
            throw new AiUnavailableException("The AI model took too long. Try again");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiUnavailableException("The request was interrupted");
        } catch (ExecutionException e) {
            org.slf4j.LoggerFactory.getLogger(AiService.class).error("AI request failed", e.getCause());
            throw new AiUnavailableException("The AI assistant is not available right now");
        }
    }
}

