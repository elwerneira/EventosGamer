package Informacion.Eventos;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id @Column(name = "token_hash", length = 64)
    String tokenHash;
    @Column(nullable = false, length = 254)
    String email;
    @Column(name = "expires_at", nullable = false)
    Instant expiresAt;
    @Column(nullable = false)
    boolean used;

    protected RefreshToken() {}

    RefreshToken(String tokenHash, String email, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.email = email;
        this.expiresAt = expiresAt;
    }
}
