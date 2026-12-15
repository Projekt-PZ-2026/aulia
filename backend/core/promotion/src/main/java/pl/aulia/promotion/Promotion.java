package pl.aulia.promotion;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "promotions")
class Promotion {

  @Id @GeneratedValue private UUID id;

  private UUID listingId;

  @Enumerated(EnumType.STRING)
  private Kind kind;

  private Instant startsAt;

  private Instant endsAt;

  @Enumerated(EnumType.STRING)
  private Status status;

  private UUID grantedBy;

  private BigDecimal priceAmount;

  private Instant createdAt;

  enum Kind {
    FEATURED,
    TOP_SEARCH,
    HIGHLIGHT
  }

  enum Status {
    SCHEDULED,
    ACTIVE,
    ENDED,
    CANCELLED
  }
}
