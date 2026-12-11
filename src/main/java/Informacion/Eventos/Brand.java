package Informacion.Eventos;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "brands")
public class Brand {
    @Id @Column(length = 36)
    String id;
    @Column(name = "owner_email", nullable = false, length = 254)
    String ownerEmail;
    @Column(nullable = false, length = 80)
    String name;
    @Column(nullable = false, length = 160)
    String message;
    @Column(nullable = false, length = 300)
    String url;
    @Column(name = "show_home", nullable = false)
    boolean showHome;
    @Column(name = "show_search", nullable = false)
    boolean showSearch;
    @Column(name = "show_detail", nullable = false)
    boolean showDetail;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "brand_events", joinColumns = @JoinColumn(name = "brand_id"))
    @Column(name = "event_id", nullable = false)
    Set<Long> eventIds = new HashSet<>();

    protected Brand() {}

    Brand(String id, String ownerEmail) {
        this.id = id;
        this.ownerEmail = ownerEmail;
    }

    public record View(String id, String name, String message, String url, boolean showHome,
            boolean showSearch, boolean showDetail, Set<Long> eventIds) {}

    View view() {
        return new View(id, name, message, url, showHome, showSearch, showDetail, Set.copyOf(eventIds));
    }
}
