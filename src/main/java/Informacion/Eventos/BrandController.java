package Informacion.Eventos;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/empresa/marcas")
public class BrandController {
    private final BrandService brands;
    private final EventRepository events;

    public BrandController(BrandService brands, EventRepository events) {
        this.brands = brands;
        this.events = events;
    }

    @GetMapping
    String list(Principal principal, Model model) {
        model.addAttribute("form", new BrandForm("", "", "", true, false, false, Set.of()));
        return page(null, principal, model);
    }

    @GetMapping("/{id}")
    String edit(@PathVariable String id, Principal principal, Model model) {
        var brand = brands.find(id, principal.getName());
        model.addAttribute("form", new BrandForm(brand.name(), brand.message(), brand.url(),
            brand.showHome(), brand.showSearch(), brand.showDetail(), brand.eventIds()));
        return page(id, principal, model);
    }

    @PostMapping
    String create(@Valid @ModelAttribute("form") BrandForm form, BindingResult errors, Principal principal, Model model) {
        if (errors.hasErrors()) return page(null, principal, model);
        brands.create(form, principal.getName());
        return "redirect:/empresa/marcas?saved";
    }

    @PostMapping("/{id}")
    String update(@PathVariable String id, @Valid @ModelAttribute("form") BrandForm form, BindingResult errors,
            Principal principal, Model model) {
        if (errors.hasErrors()) return page(id, principal, model);
        brands.update(id, form, principal.getName());
        return "redirect:/empresa/marcas?saved";
    }

    @PostMapping("/{id}/eliminar")
    String delete(@PathVariable String id, Principal principal) {
        brands.delete(id, principal.getName());
        return "redirect:/empresa/marcas?deleted";
    }

    private String page(String editing, Principal principal, Model model) {
        model.addAttribute("editing", editing);
        model.addAttribute("brands", brands.mine(principal.getName()));
        model.addAttribute("events", events.search(null, null, null));
        return "Marcas";
    }
}
