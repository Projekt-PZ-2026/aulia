package pl.aulia.listings;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "listing_levels")
class ListingLevel {

  @EmbeddedId private Id id;

  @Embeddable
  record Id(UUID listingId, @Enumerated(EnumType.STRING) Level level) implements Serializable {}

  enum Level {
    PRESCHOOL,
    SP_1_3,
    SP_4_8,
    HIGH_SCHOOL,
    UNIVERSITY,
    ADULT
  }
}
