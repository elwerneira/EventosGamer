package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RefreshTokenServiceTest {
    private final RefreshTokenRepository repository = mock(RefreshTokenRepository.class);
    private final RefreshTokenService service = new RefreshTokenService(repository);

    private void stored(String token, Instant expiresAt) {
        when(repository.findById(RefreshTokenService.hash(token)))
            .thenReturn(Optional.of(new RefreshToken(RefreshTokenService.hash(token), "user@test.cl", expiresAt)));
    }

    @Test void expiredOrUnknownTokensAreRejectedWithoutRevoking() {
        stored("vencido", Instant.now().minusSeconds(1));
        assertThat(service.consume("vencido")).isEmpty();
        assertThat(service.consume("desconocido")).isEmpty();
        service.revoke("desconocido");
        verify(repository, never()).deleteByEmail(anyString());
    }

    @Test void reusingATokenRevokesEverySessionOfTheAccount() {
        stored("robado", Instant.now().plusSeconds(60));
        when(repository.markUsed(anyString())).thenReturn(0);
        assertThat(service.consume("robado")).isEmpty();
        verify(repository).deleteByEmail("user@test.cl");
    }
}
