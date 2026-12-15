package pl.aulia.listings;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "favorites")
class Favorite {

  @EmbeddedId private Id id;

  private Instant createdAt;

  @Embeddable
  record Id(UUID userId, UUID listingId) implements Serializable {}
}
