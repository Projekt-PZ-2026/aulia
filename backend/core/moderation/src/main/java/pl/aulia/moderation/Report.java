package pl.aulia.moderation;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reports")
class Report {

  @Id @GeneratedValue private UUID id;

  private UUID reporterUserId;

  @Enumerated(EnumType.STRING)
  private TargetType targetType;

  private UUID targetId;

  @Enumerated(EnumType.STRING)
  private Reason reason;

  private String description;

  private Short priority;

  @Enumerated(EnumType.STRING)
  private Status status;

  private UUID assignedTo;

  private Instant createdAt;

  private Instant resolvedAt;

  enum TargetType {
    LISTING,
    REVIEW,
    USER,
    ORGANIZATION,
    EVENT
  }

  enum Reason {
    CHILD_SAFETY,
    ILLEGAL_CONTENT,
    FRAUD,
    IMPERSONATION,
    HARASSMENT,
    SPAM,
    FAKE_REVIEW,
    OTHER
  }

  enum Status {
    OPEN,
    IN_REVIEW,
    RESOLVED,
    DISMISSED
  }
}
