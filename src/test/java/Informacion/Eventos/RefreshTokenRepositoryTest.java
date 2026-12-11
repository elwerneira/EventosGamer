package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class RefreshTokenRepositoryTest {
    @Autowired RefreshTokenRepository repository;

    @Test void aTokenIsMarkedUsedOnlyOnce() {
        repository.saveAndFlush(new RefreshToken("a".repeat(64), "player2@eventos.test", Instant.now().plusSeconds(60)));
        assertThat(repository.markUsed("a".repeat(64))).isOne();
        assertThat(repository.markUsed("a".repeat(64))).isZero();
        repository.deleteByEmail("player2@eventos.test");
        assertThat(repository.count()).isZero();
    }
}
