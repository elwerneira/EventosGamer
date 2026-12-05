package Informacion.Eventos;

import jakarta.validation.constraints.*;

public record CommentModerationForm(@NotNull Decision decision, @NotBlank @Size(max = 240) String reason) {
    public enum Decision { APPROVED, HIDDEN }
}
