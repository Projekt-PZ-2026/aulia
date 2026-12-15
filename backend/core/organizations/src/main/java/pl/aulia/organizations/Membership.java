package pl.aulia.organizations;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "memberships")
class Membership {

  @Id @GeneratedValue private UUID id;

  private UUID organizationId;

  private UUID userId;

  @Enumerated(EnumType.STRING)
  private Role role;

  @Enumerated(EnumType.STRING)
  private Status status;

  private String title;

  private UUID invitedBy;

  private Instant createdAt;

  private Instant activatedAt;

  private Instant endedAt;

  enum Role {
    AFFILIATED,
    PUBLISHER,
    ADMIN
  }

  enum Status {
    INVITED,
    REQUESTED,
    ACTIVE,
    REVOKED,
    LEFT
  }
}
