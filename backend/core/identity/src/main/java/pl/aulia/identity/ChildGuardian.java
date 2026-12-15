package pl.aulia.identity;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "child_guardians")
class ChildGuardian {

  @EmbeddedId private Id id;

  @Enumerated(EnumType.STRING)
  private Relation relation;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant addedAt;

  @Embeddable
  record Id(UUID childProfileId, UUID userId) implements Serializable {}

  enum Relation {
    PARENT,
    LEGAL_GUARDIAN
  }

  enum Status {
    INVITED,
    ACTIVE,
    REMOVED
  }
}
