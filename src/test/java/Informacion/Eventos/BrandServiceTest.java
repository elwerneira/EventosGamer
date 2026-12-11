package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class BrandServiceTest {
    private final BrandRepository brands = mock(BrandRepository.class);
    private final AccountRoleRepository roles = mock(AccountRoleRepository.class);
    private final EventJpaRepository events = mock(EventJpaRepository.class);
    private final BrandService service = new BrandService(brands, roles, events);

    private void company(String email, AccountRole.Role role) {
        when(roles.findById(email)).thenReturn(Optional.of(new AccountRole(email, role)));
    }

    @Test void onlyTheCompanyOwnerManagesABrandWithExistingEvents() {
        company("a@test.cl", AccountRole.Role.EMPRESA);
        company("user@test.cl", AccountRole.Role.USER);
        when(brands.findById("b1")).thenReturn(Optional.of(new Brand("b1", "otra@test.cl")));
        var form = new BrandForm("Vector", "Hola", "", true, false, false, Set.of(99L));
        assertThatThrownBy(() -> service.create(form, "user@test.cl")).isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("403");
        assertThatThrownBy(() -> service.mine("nadie@test.cl")).hasMessageContaining("403");
        assertThatThrownBy(() -> service.delete("b1", "a@test.cl")).hasMessageContaining("404");
        assertThatThrownBy(() -> service.create(form, "a@test.cl")).hasMessageContaining("400");
        verify(brands, never()).save(any());
        verify(brands, never()).delete(any());
    }
}
