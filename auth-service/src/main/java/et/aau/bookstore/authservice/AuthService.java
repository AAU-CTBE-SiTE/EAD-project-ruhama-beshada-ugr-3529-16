package et.aau.bookstore.authservice;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtEncoder jwt;

    public AuthService(UserRepository users, PasswordEncoder passwords, JwtEncoder jwt) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
    }

    @Transactional
    public TokenResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }
        return token(users.save(new User(email, passwords.encode(r.password()), Role.CUSTOMER)));
    }

    public TokenResponse login(LoginRequest r) {
        User user = users.findByEmail(r.email().trim().toLowerCase())
                .filter(u -> passwords.matches(r.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Wrong email or password"));
        return token(user);
    }

    private TokenResponse token(User user) {
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(2, ChronoUnit.HOURS))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(value, user.getRole().name());
    }
}
