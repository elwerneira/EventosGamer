package Informacion.Eventos;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comment_moderation")
public class CommentModeration {
    public enum Status { PENDING, APPROVED, HIDDEN }
    @Id @Column(name = "comment_id", length = 36) String commentId;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) Status status;
    @Column(nullable = false, length = 240) String reason = "";
    @Column(name = "reviewed_by", length = 254) String reviewedBy;
    @Column(name = "reviewed_at") LocalDateTime reviewedAt;
    protected CommentModeration() {}
    CommentModeration(String commentId) { this.commentId = commentId; status = Status.PENDING; }
}
