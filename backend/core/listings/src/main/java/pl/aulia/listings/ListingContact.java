package pl.aulia.listings;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "listing_contacts")
class ListingContact {

  @Id @GeneratedValue private UUID id;

  private UUID listingId;

  @Enumerated(EnumType.STRING)
  private Type type;

  private String value;

  private String label;

  private Short sortOrder;

  enum Type {
    PHONE,
    EMAIL,
    MESSENGER,
    WHATSAPP,
    SIGNAL,
    DISCORD,
    WEBSITE,
    OTHER
  }
}
