package Informacion.Eventos;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, String> {
    List<Brand> findByOwnerEmailOrderByName(String ownerEmail);
    List<Brand> findByShowHomeTrueOrderByName();
    List<Brand> findByShowSearchTrueOrderByName();
    List<Brand> findByShowDetailTrueOrderByName();
    List<Brand> findByEventIdsContainingOrderByName(Long eventId);
}
