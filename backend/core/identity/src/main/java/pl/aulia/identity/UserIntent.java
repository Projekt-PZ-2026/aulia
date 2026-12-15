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
@Table(name = "user_intents")
class UserIntent {

  @EmbeddedId private Id id;

  private Short sortOrder;

  private Instant createdAt;

  @Embeddable
  record Id(UUID userId, @Enumerated(EnumType.STRING) Intent intent) implements Serializable {}

  enum Intent {
    FOR_CHILD,
    FOR_MYSELF,
    TEACHING,
    SCHOOL_STAFF,
    ORG_STAFF
  }
}
