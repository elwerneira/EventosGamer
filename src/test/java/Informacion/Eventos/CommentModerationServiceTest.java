package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import static Informacion.Eventos.S6JpaFixtures.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@SpringBootTest @Transactional
class CommentModerationServiceTest {
    @Autowired EventCommentRepository comments;
    @Autowired CommentModerationRepository moderation;
    @Autowired CommentModerationService service;
    @Autowired AccountRoleRepository roles;
    @Test @WithMockUser(username="player1@eventos.test",roles="ADMIN")
    void legacyCommentCanBeHiddenAndRestoredWithoutChangingItsContent() {
        comments.saveAndFlush(comment("s7-review",1,"Crítica respetuosa",LocalDateTime.now()));
        var legacy=service.list(CommentModeration.Status.APPROVED,0).get(0);
        assertThat(legacy.reviewedAt()).isNull(); assertThat(legacy.reason()).isEmpty();
        var hidden=service.review("s7-review",new CommentModerationForm(CommentModerationForm.Decision.HIDDEN,"  Revisión contextual  "));
        assertThat(hidden.status()).isEqualTo(CommentModeration.Status.HIDDEN);
        assertThat(hidden.reason()).isEqualTo("Revisión contextual");
        assertThat(hidden.reviewedBy()).isEqualTo("player1@eventos.test"); assertThat(hidden.reviewedAt()).isNotNull();
        assertThat(service.list(CommentModeration.Status.HIDDEN,0)).hasSize(1);
        service.review("s7-review",new CommentModerationForm(CommentModerationForm.Decision.APPROVED,"Opinión respetuosa"));
        assertThat(comments.findById("s7-review").orElseThrow().body).isEqualTo("Crítica respetuosa");
        assertThat(service.list(CommentModeration.Status.APPROVED,0)).hasSize(1);
        assertThatThrownBy(()->service.review("missing",new CommentModerationForm(CommentModerationForm.Decision.HIDDEN,"Motivo")))
            .isInstanceOf(ResponseStatusException.class).hasMessageContaining("404");
        assertThatThrownBy(()->service.list(CommentModeration.Status.PENDING,-1)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(()->service.list(null,0)).isInstanceOf(ResponseStatusException.class);
    }
    @Test @WithMockUser(username="player1@eventos.test",roles="ADMIN")
    void revokedDatabaseRoleCannotModerateDespiteOldSessionAuthority() {
        roles.saveAndFlush(new AccountRole("player1@eventos.test",AccountRole.Role.USER));
        assertThatThrownBy(()->service.list(CommentModeration.Status.PENDING,0)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
    }
    @Test void missingAuthenticationIsDeniedByTheService() {
        SecurityContextHolder.clearContext();
        assertThatThrownBy(()->service.list(CommentModeration.Status.PENDING,0)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
    }
    @Test @WithMockUser(username="missing@eventos.test",roles="ADMIN")
    void missingDatabaseAccountIsDenied() {
        assertThatThrownBy(()->service.list(CommentModeration.Status.PENDING,0)).isInstanceOf(ResponseStatusException.class).hasMessageContaining("403");
    }
}
