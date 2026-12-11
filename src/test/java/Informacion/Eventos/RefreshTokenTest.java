package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RefreshTokenTest {
    @Test void startsUnused() {
        var token = new RefreshToken("hash", "user@test.cl", Instant.EPOCH);
        assertThat(token.used).isFalse();
        assertThat(token.email).isEqualTo("user@test.cl");
    }
}
