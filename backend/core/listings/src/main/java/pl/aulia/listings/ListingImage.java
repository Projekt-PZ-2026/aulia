package pl.aulia.listings;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "listing_images")
class ListingImage {

  @EmbeddedId private Id id;

  private Short sortOrder;

  @Embeddable
  record Id(UUID listingId, UUID fileId) implements Serializable {}
}
