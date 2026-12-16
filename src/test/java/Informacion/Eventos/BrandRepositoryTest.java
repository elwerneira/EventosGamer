package Informacion.Eventos;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class BrandRepositoryTest {
    @Autowired BrandRepository repository;

    @Test void filtersBySectionOwnerAndEvent() {
        var brand = new Brand("b1", "player2@eventos.test");
        brand.name = "Vector";
        brand.message = "Mensaje";
        brand.url = "";
        brand.showSearch = true;
        brand.eventIds.add(1L);
        brand = repository.saveAndFlush(brand);
        assertThat(repository.findByShowSearchTrueOrderByName()).containsExactly(brand);
        assertThat(repository.findByShowHomeTrueOrderByName()).isEmpty();
        assertThat(repository.findByShowDetailTrueOrderByName()).isEmpty();
        assertThat(repository.findByOwnerEmailOrderByName("player2@eventos.test")).containsExactly(brand);
        assertThat(repository.findByEventIdsContainingOrderByName(1L)).containsExactly(brand);
        assertThat(repository.findByEventIdsContainingOrderByName(2L)).isEmpty();
    }
}
