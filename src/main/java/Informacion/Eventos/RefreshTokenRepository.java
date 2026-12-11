package Informacion.Eventos;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    // Atómico: de dos renovaciones simultáneas con el mismo token, solo una obtiene 1.
    @Modifying
    @Query("update RefreshToken t set t.used = true where t.tokenHash = ?1 and t.used = false")
    int markUsed(String tokenHash);

    void deleteByEmail(String email);

    void deleteByExpiresAtBefore(Instant moment);
}
