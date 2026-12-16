package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import java.util.Set;
import org.junit.jupiter.api.Test;

class BrandTest {
    @Test void viewCopiesTheSelectedEvents() {
        var brand = new Brand("id", "empresa@test.cl");
        brand.name = "Vector";
        brand.eventIds.add(1L);
        var view = brand.view();
        brand.eventIds.add(2L);
        assertThat(view.name()).isEqualTo("Vector");
        assertThat(view.eventIds()).isEqualTo(Set.of(1L));
    }
}
