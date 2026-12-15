package pl.aulia.shared;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "files")
class StoredFile {

  @Id @GeneratedValue private UUID id;

  private UUID ownerUserId;

  @Enumerated(EnumType.STRING)
  private Purpose purpose;

  private String storageKey;

  private String mimeType;

  private Long sizeBytes;

  @JdbcTypeCode(SqlTypes.CHAR)
  private String sha256;

  private boolean encrypted;

  @Enumerated(EnumType.STRING)
  private ScanStatus scanStatus;

  private Instant deleteAfter;

  private Instant createdAt;

  enum Purpose {
    AVATAR,
    ORG_LOGO,
    LISTING_IMAGE,
    ORG_PROOF,
    BACKGROUND_CHECK,
    AD_IMAGE
  }

  enum ScanStatus {
    PENDING,
    CLEAN,
    INFECTED,
    FAILED
  }
}
