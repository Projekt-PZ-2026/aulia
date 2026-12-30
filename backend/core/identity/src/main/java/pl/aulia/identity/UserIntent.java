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
@Table(name = "user_intents")
class UserIntent implements Persistable<UserIntent.Id> {

  @EmbeddedId private Id id;

  @Column(nullable = false)
  private short sortOrder;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected UserIntent() {}

  UserIntent(UUID userId, Intent intent, short sortOrder) {
    this.id = new Id(userId, intent);
    this.sortOrder = sortOrder;
  }

  @PrePersist
  void onCreate() {
    if (createdAt == null) {
      createdAt = Instant.now();
    }
  }

  @Override
  public Id getId() {
    return id;
  }

  @Override
  public boolean isNew() {
    return createdAt == null;
  }

  short getSortOrder() {
    return sortOrder;
  }

  void setSortOrder(short sortOrder) {
    this.sortOrder = sortOrder;
  }

  Instant getCreatedAt() {
    return createdAt;
  }

  @Embeddable
  record Id(
      @Column(nullable = false, updatable = false) UUID userId,
      @Enumerated(EnumType.STRING) @Column(nullable = false, updatable = false, length = 16)
          Intent intent)
      implements Serializable {}

  enum Intent {
    FOR_CHILD,
    FOR_MYSELF,
    TEACHING,
    SCHOOL_STAFF,
    ORG_STAFF
  }
}
