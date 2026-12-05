package Informacion.Eventos;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.Test;
class CommentModerationTest {
    @Test void newCommentStartsPendingWithoutReviewer() {
        var item = new CommentModeration("comment-id");
        assertThat(item.commentId).isEqualTo("comment-id");
        assertThat(item.status).isEqualTo(CommentModeration.Status.PENDING);
        assertThat(item.reason).isEmpty(); assertThat(item.reviewedBy).isNull(); assertThat(item.reviewedAt).isNull();
    }
}
