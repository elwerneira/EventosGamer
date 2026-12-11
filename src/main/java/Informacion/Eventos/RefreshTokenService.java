package Informacion.Eventos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RefreshTokenService {
    static final Duration LIFETIME = Duration.ofDays(7);
    private static final SecureRandom RANDOM = new SecureRandom();
    private final RefreshTokenRepository tokens;

    public RefreshTokenService(RefreshTokenRepository tokens) {
        this.tokens = tokens;
    }

    public String issue(String email) {
        tokens.deleteByExpiresAtBefore(Instant.now());
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.save(new RefreshToken(hash(token), email, Instant.now().plus(LIFETIME)));
        return token;
    }

    // Devuelve vacío en lugar de lanzar para que la revocación por reutilización se confirme en la base.
    public Optional<String> consume(String token) {
        var stored = tokens.findById(hash(token)).filter(t -> t.expiresAt.isAfter(Instant.now()));
        if (stored.isEmpty()) return Optional.empty();
        String email = stored.get().email;
        if (tokens.markUsed(hash(token)) == 0) {
            tokens.deleteByEmail(email);
            return Optional.empty();
        }
        return Optional.of(email);
    }

    public void revoke(String token) {
        tokens.findById(hash(token)).ifPresent(stored -> tokens.deleteByEmail(stored.email));
    }

    // En la base solo queda el hash: una copia de la tabla no permite renovar sesiones.
    static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
