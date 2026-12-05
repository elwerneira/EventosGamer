package Informacion.Eventos;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventCommentRepository extends JpaRepository<EventComment, String> {
    List<EventComment> findTop50ByEventIdOrderByCreatedAtDesc(long eventId);
    long countByEventId(long eventId);

    @Query("select c from EventComment c where c.eventId = :eventId and not exists "
        + "(select m.commentId from CommentModeration m where m.commentId = c.id and m.status <> :approved) "
        + "order by c.createdAt desc, c.id")
    List<EventComment> findVisible(long eventId, CommentModeration.Status approved, Pageable pageable);

    @Query("select count(c) from EventComment c where c.eventId = :eventId and not exists "
        + "(select m.commentId from CommentModeration m where m.commentId = c.id and m.status <> :approved)")
    long countVisible(long eventId, CommentModeration.Status approved);

    @Query("select c from EventComment c left join CommentModeration m on m.commentId = c.id "
        + "where m.status = :status or (m.commentId is null and :status = :approved) order by c.createdAt, c.id")
    List<EventComment> findForReview(CommentModeration.Status status, CommentModeration.Status approved, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from EventComment c where c.id = :id")
    Optional<EventComment> findLockedById(String id);
}
