package pl.aulia.reviews;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "review_replies")
class ReviewReply {

  @Id private UUID reviewId;

  private UUID authorUserId;

  private String content;

  private Instant createdAt;
}
