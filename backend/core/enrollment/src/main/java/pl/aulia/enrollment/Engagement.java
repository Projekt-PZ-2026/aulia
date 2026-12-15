package pl.aulia.enrollment;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "engagements")
class Engagement {

  @Id @GeneratedValue private UUID id;

  private UUID listingId;

  private UUID providerUserId;

  private UUID clientUserId;

  private UUID childProfileId;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant createdAt;

  private Instant confirmedAt;

  private Instant endedAt;

  enum Status {
    REQUESTED,
    CONFIRMED,
    DECLINED,
    ENDED
  }
}
