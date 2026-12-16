package Informacion.Eventos;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class BrandService {
    private final BrandRepository brands;
    private final AccountRoleRepository roles;
    private final EventJpaRepository events;

    public BrandService(BrandRepository brands, AccountRoleRepository roles, EventJpaRepository events) {
        this.brands = brands;
        this.roles = roles;
        this.events = events;
    }

    public List<Brand.View> forHome() { return views(brands.findByShowHomeTrueOrderByName()); }
    public List<Brand.View> forSearch() { return views(brands.findByShowSearchTrueOrderByName()); }
    public List<Brand.View> forDetail() { return views(brands.findByShowDetailTrueOrderByName()); }
    public List<Brand.View> presentAt(long eventId) { return views(brands.findByEventIdsContainingOrderByName(eventId)); }

    public List<Brand.View> mine(String email) {
        requireCompany(email);
        return views(brands.findByOwnerEmailOrderByName(email));
    }

    public Brand.View find(String id, String email) { return owned(id, email).view(); }

    public void create(BrandForm form, String email) {
        requireCompany(email);
        var brand = new Brand(UUID.randomUUID().toString(), email);
        apply(brand, form);
        brands.save(brand);
    }

    public void update(String id, BrandForm form, String email) { apply(owned(id, email), form); }

    public void delete(String id, String email) { brands.delete(owned(id, email)); }

    // El rol se consulta en la base: una sesión antigua no conserva el permiso retirado.
    private void requireCompany(String email) {
        if (roles.findById(email).map(r -> r.role != AccountRole.Role.EMPRESA).orElse(true)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    // Una marca ajena responde igual que una inexistente.
    private Brand owned(String id, String email) {
        requireCompany(email);
        return brands.findById(id).filter(brand -> brand.ownerEmail.equals(email))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void apply(Brand brand, BrandForm form) {
        if (!form.eventIds().stream().allMatch(id -> id != null && events.existsById(id))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Evento no válido.");
        }
        brand.name = form.name();
        brand.message = form.message();
        brand.url = form.url();
        brand.showHome = form.showHome();
        brand.showSearch = form.showSearch();
        brand.showDetail = form.showDetail();
        brand.eventIds = new HashSet<>(form.eventIds());
    }

    private static List<Brand.View> views(List<Brand> found) {
        return found.stream().map(Brand::view).toList();
    }
}
