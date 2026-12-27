package et.aau.bookstore.aiservice;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AiService service;

    public AiController(AiService service) { this.service = service; }

    @PostMapping("/ask")
    public AskResponse ask(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AskRequest request) {
        return service.ask(request.question(), jwt.getTokenValue(), "ADMIN".equals(jwt.getClaimAsString("role")));
    }
}
