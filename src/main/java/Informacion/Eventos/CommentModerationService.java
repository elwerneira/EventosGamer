package Informacion.Eventos;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentModerationService {
    public record Review(String id, long eventId, String author, String body, LocalDateTime createdAt,
            CommentModeration.Status status, String reason, String reviewedBy, LocalDateTime reviewedAt) {}
    private final EventCommentRepository comments;
    private final CommentModerationRepository moderation;
    private final AccountRoleRepository roles;

    public CommentModerationService(EventCommentRepository comments, CommentModerationRepository moderation,
            AccountRoleRepository roles) {
        this.comments = comments; this.moderation = moderation; this.roles = roles;
    }

    private String administrator() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || roles.findById(auth.getName()).map(r -> r.role != AccountRole.Role.ADMIN).orElse(true)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return auth.getName();
    }

    @Transactional(readOnly = true)
    public List<Review> list(CommentModeration.Status status, int page) {
        administrator();
        if (status == null || page < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return comments.findForReview(status, CommentModeration.Status.APPROVED, PageRequest.of(page, 20))
            .stream().map(c -> view(c, moderation.findById(c.id).orElse(null))).toList();
    }

    @Transactional
    public Review review(String id, CommentModerationForm form) {
        String actor = administrator();
        var comment = comments.findLockedById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var item = moderation.findById(id).orElseGet(() -> new CommentModeration(id));
        item.status = CommentModeration.Status.valueOf(form.decision().name());
        item.reason = form.reason().trim(); item.reviewedBy = actor; item.reviewedAt = LocalDateTime.now();
        return view(comment, moderation.saveAndFlush(item));
    }

    private Review view(EventComment c, CommentModeration m) {
        return new Review(c.id, c.eventId, c.authorEmail, c.body, c.createdAt,
            m == null ? CommentModeration.Status.APPROVED : m.status, m == null ? "" : m.reason,
            m == null ? null : m.reviewedBy, m == null ? null : m.reviewedAt);
    }
}
