package et.aau.bookstore.aiservice;
import java.util.List;
public record AskResponse(String answer, List<String> toolsUsed, List<Object> orders) {}
