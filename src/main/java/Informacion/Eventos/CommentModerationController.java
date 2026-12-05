package Informacion.Eventos;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/comentarios")
public class CommentModerationController {
    private final CommentModerationService moderation;
    public CommentModerationController(CommentModerationService moderation) { this.moderation = moderation; }

    @GetMapping
    String list(@RequestParam(defaultValue = "PENDING") CommentModeration.Status status,
            @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("comments", moderation.list(status, page));
        model.addAttribute("status", status); model.addAttribute("page", page);
        return "AdminComentarios";
    }

    @PostMapping("/{id}")
    String review(@PathVariable String id, @Valid @ModelAttribute CommentModerationForm form,
            BindingResult errors, RedirectAttributes flash) {
        if (errors.hasErrors()) flash.addFlashAttribute("error", "Selecciona una decisión y escribe un motivo de 1 a 240 caracteres.");
        else {
            moderation.review(id, form);
            flash.addFlashAttribute("message", "Revisión guardada. El contenido del comentario se conserva.");
        }
        return "redirect:/admin/comentarios";
    }
}
