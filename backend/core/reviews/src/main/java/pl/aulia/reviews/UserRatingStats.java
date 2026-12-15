package pl.aulia.reviews;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_rating_stats")
class UserRatingStats {

  @Id private UUID userId;

  private Integer reviewsCount;

  private Integer ratingSum;

  private BigDecimal ratingAvg;

  private Instant updatedAt;
}
