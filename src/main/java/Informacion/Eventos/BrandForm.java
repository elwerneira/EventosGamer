package Informacion.Eventos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record BrandForm(
        @NotBlank(message = "Ingresa el nombre de la marca.")
        @Size(max = 80, message = "Usa hasta 80 caracteres en el nombre.") String name,
        @NotBlank(message = "Ingresa el mensaje publicitario.")
        @Size(max = 160, message = "Usa hasta 160 caracteres en el mensaje.") String message,
        @Size(max = 300, message = "Usa hasta 300 caracteres en el enlace.")
        @Pattern(regexp = "(?:https?://[^\\s<>\"']+)?", message = "El enlace debe comenzar con http o https.") String url,
        boolean showHome, boolean showSearch, boolean showDetail, Set<Long> eventIds) {
    public BrandForm {
        name = name == null ? "" : name.trim();
        message = message == null ? "" : message.trim();
        url = url == null ? "" : url.trim();
        eventIds = eventIds == null ? Set.of() : eventIds;
    }
}
