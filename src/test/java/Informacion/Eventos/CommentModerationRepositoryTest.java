package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import static Informacion.Eventos.S6JpaFixtures.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
@SpringBootTest @Transactional
class CommentModerationRepositoryTest {
    @Autowired EventCommentRepository comments;
    @Autowired CommentModerationRepository moderation;
    @Test void visibilityIncludesLegacyButFiltersBeforeLimitingAndCounting() {
        var time = LocalDateTime.now();
        comments.saveAndFlush(comment("s7-legacy", 1, "Anterior", time.minusDays(1)));
        for (int i=0; i<51; i++) {
            String id="s7-pending-"+i;
            comments.saveAndFlush(comment(id,1,"Pendiente",time.plusSeconds(i)));
            moderation.saveAndFlush(new CommentModeration(id));
        }
        assertThat(moderation.findById("s7-pending-0").orElseThrow().status).isEqualTo(CommentModeration.Status.PENDING);
        assertThat(comments.findVisible(1,CommentModeration.Status.APPROVED,PageRequest.of(0,50)))
            .extracting(c->c.id).containsExactly("s7-legacy");
        assertThat(comments.countVisible(1,CommentModeration.Status.APPROVED)).isEqualTo(1);
        assertThat(comments.findForReview(CommentModeration.Status.PENDING,CommentModeration.Status.APPROVED,PageRequest.of(0,20))).hasSize(20);
    }
}
