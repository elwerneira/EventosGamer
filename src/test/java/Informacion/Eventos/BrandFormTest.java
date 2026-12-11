package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import jakarta.validation.Validation;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BrandFormTest {
    @Test void trimsValuesAndRejectsUnsafeLinks() {
        var empty = new BrandForm(null, null, null, false, false, false, null);
        assertThat(empty.url()).isEmpty();
        assertThat(empty.eventIds()).isEmpty();
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var unsafe = new BrandForm(" Vector ", "Hola", "javascript:alert(1)", true, false, false, Set.of());
            assertThat(unsafe.name()).isEqualTo("Vector");
            assertThat(factory.getValidator().validate(unsafe)).extracting(v -> v.getPropertyPath().toString())
                .containsExactly("url");
        }
    }
}
