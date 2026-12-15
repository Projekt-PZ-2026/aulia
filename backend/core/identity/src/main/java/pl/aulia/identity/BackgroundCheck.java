package pl.aulia.identity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "background_checks")
class BackgroundCheck {

  @Id @GeneratedValue private UUID id;

  private UUID userId;

  @Enumerated(EnumType.STRING)
  private Status status;

  private UUID documentFileId;

  private LocalDate documentIssuedAt;

  private Instant submittedAt;

  private UUID reviewedBy;

  private Instant reviewedAt;

  private LocalDate validUntil;

  private String rejectionReason;

  enum Status {
    PENDING,
    APPROVED,
    REJECTED,
    EXPIRED,
    REVOKED
  }
}
