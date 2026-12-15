package pl.aulia.listings;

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
@Table(name = "listings")
class Listing {

  @Id @GeneratedValue private UUID id;

  @Enumerated(EnumType.STRING)
  private Type type;

  private UUID authorUserId;

  private UUID organizationId;

  private UUID categoryId;

  private String title;

  private String description;

  @Enumerated(EnumType.STRING)
  private Mode mode;

  private UUID addressId;

  private Short serviceRadiusKm;

  @Enumerated(EnumType.STRING)
  private PriceType priceType;

  private BigDecimal priceMin;

  private BigDecimal priceMax;

  private Short minAge;

  private Short maxAge;

  private boolean forMinors;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant publishedAt;

  private Instant expiresAt;

  private Instant createdAt;

  private Instant updatedAt;

  enum Type {
    TUTORING,
    INSTRUCTOR_OFFER,
    SCHOOL_REQUEST,
    EVENT
  }

  enum Mode {
    ONLINE,
    STATIONARY,
    HYBRID,
    AT_CLIENT
  }

  enum PriceType {
    FREE,
    PER_HOUR,
    PER_SESSION,
    PER_COURSE,
    TO_AGREE
  }

  enum Status {
    DRAFT,
    PUBLISHED,
    PAUSED,
    CLOSED,
    EXPIRED,
    REMOVED
  }
}
