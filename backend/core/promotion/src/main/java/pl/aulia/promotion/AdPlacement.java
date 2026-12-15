package pl.aulia.promotion;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ad_placements")
class AdPlacement {

  @Id @GeneratedValue private UUID id;

  private String advertiserName;

  private UUID imageFileId;

  private String targetUrl;

  @Enumerated(EnumType.STRING)
  private Slot slot;

  private UUID categoryId;

  private Instant startsAt;

  private Instant endsAt;

  private boolean active;

  private Long impressions;

  private Long clicks;

  enum Slot {
    HOME_BANNER,
    SEARCH_INLINE,
    LISTING_BOTTOM
  }
}
