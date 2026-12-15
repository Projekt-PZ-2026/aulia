package pl.aulia.reviews;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_rating_stats")
class EventRatingStats {

  @Id private UUID eventId;

  private Integer reviewsCount;

  private Integer ratingSum;

  private BigDecimal ratingAvg;

  private Instant updatedAt;
}
