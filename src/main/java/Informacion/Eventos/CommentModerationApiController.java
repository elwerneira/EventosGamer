package Informacion.Eventos;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comentarios")
public class CommentModerationApiController {
    private final CommentModerationService moderation;
    public CommentModerationApiController(CommentModerationService moderation) { this.moderation = moderation; }

    @GetMapping
    List<CommentModerationService.Review> list(
            @RequestParam(defaultValue = "PENDING") CommentModeration.Status status,
            @RequestParam(defaultValue = "0") int page) { return moderation.list(status, page); }

    @PutMapping("/{id}")
    CommentModerationService.Review review(@PathVariable String id,
            @Valid @RequestBody CommentModerationForm form) { return moderation.review(id, form); }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    ResponseEntity<Map<String, String>> invalid() {
        return ResponseEntity.badRequest().body(Map.of("error", "invalid_request"));
    }
}
