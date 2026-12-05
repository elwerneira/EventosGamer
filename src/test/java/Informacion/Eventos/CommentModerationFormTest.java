package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
class CommentModerationFormTest {
    @Test void reviewRequiresDecisionAndReasonWithinLimit() {
        try(var factory=Validation.buildDefaultValidatorFactory()) {
            var validator=factory.getValidator();
            assertThat(validator.validate(new CommentModerationForm(null,"  "))).hasSize(2);
            assertThat(validator.validate(new CommentModerationForm(CommentModerationForm.Decision.HIDDEN,"x".repeat(241)))).hasSize(1);
            assertThat(validator.validate(new CommentModerationForm(CommentModerationForm.Decision.APPROVED,"x".repeat(240)))).isEmpty();
        }
    }
}
