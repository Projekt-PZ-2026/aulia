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
@Table(name = "moderation_actions")
class ModerationAction {

  @Id @GeneratedValue private UUID id;

  private UUID moderatorId;

  private UUID reportId;

  @Enumerated(EnumType.STRING)
  private TargetType targetType;

  private UUID targetId;

  @Enumerated(EnumType.STRING)
  private Action action;

  private String statementOfReasons;

  private Instant expiresAt;

  private Instant createdAt;

  enum TargetType {
    LISTING,
    REVIEW,
    USER,
    ORGANIZATION,
    EVENT,
    BACKGROUND_CHECK
  }

  enum Action {
    APPROVE,
    REJECT,
    HIDE,
    REMOVE,
    RESTORE,
    WARN,
    SUSPEND,
    BAN
  }
}
