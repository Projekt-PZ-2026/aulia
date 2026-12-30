package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

@Entity
@Table(name = "child_guardians")
class ChildGuardian implements Persistable<ChildGuardian.Id> {

  @EmbeddedId private Id id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private Relation relation;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private Status status = Status.ACTIVE;

  @Column(nullable = false, updatable = false)
  private Instant addedAt;

  protected ChildGuardian() {}

  ChildGuardian(UUID childProfileId, UUID userId, Relation relation) {
    this.id = new Id(childProfileId, userId);
    this.relation = relation;
  }

  @PrePersist
  void onCreate() {
    if (addedAt == null) {
      addedAt = Instant.now();
    }
    if (status == null) {
      status = Status.ACTIVE;
    }
  }

  @Override
  public Id getId() {
    return id;
  }

  @Override
  public boolean isNew() {
    return addedAt == null;
  }

  Relation getRelation() {
    return relation;
  }

  void setRelation(Relation relation) {
    this.relation = relation;
  }

  Status getStatus() {
    return status;
  }

  void setStatus(Status status) {
    this.status = status;
  }

  Instant getAddedAt() {
    return addedAt;
  }

  @Embeddable
  record Id(
      @Column(nullable = false, updatable = false) UUID childProfileId,
      @Column(nullable = false, updatable = false) UUID userId)
      implements Serializable {}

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
