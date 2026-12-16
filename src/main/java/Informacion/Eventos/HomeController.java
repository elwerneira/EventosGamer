package Informacion.Eventos;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Comparator;

@Controller
public class HomeController {
    private final EventRepository events;
    private final BrandService brands;

    public HomeController(EventRepository events, BrandService brands) {
        this.brands = brands;
        this.events = events;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        var upcoming = events.search(null, null, null);
        model.addAttribute("events", upcoming.stream()
            .sorted(Comparator.comparing(Event::publishedAt, Comparator.nullsLast(Comparator.reverseOrder())))
            .map(Event::summary).toList());
        var featured = upcoming.stream().filter(Event::popular).toList();
        // Si ya pasaron los destacados, se muestran los tres eventos más cercanos para no dejar la sección vacía.
        if (featured.isEmpty()) featured = upcoming.stream().sorted(Comparator.comparing(Event::startsAt)).limit(3).toList();
        model.addAttribute("featured", featured.stream().map(Event::summary).toList());
        model.addAttribute("brands", brands.forHome());
        return "Home";
    }
}
