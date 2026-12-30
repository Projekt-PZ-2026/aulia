package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consents")
class Consent {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, updatable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, updatable = false, length = 32)
  private Type type;

  @Column(nullable = false, updatable = false, length = 20)
  private String version;

  @Column(nullable = false, updatable = false)
  private Instant grantedAt;

  private Instant revokedAt;

  protected Consent() {}

  Consent(UUID userId, Type type, String version) {
    this.userId = userId;
    this.type = type;
    this.version = version;
  }

  @PrePersist
  void onCreate() {
    if (grantedAt == null) {
      grantedAt = Instant.now();
    }
  }

  UUID getId() {
    return id;
  }

  UUID getUserId() {
    return userId;
  }

  Type getType() {
    return type;
  }

  String getVersion() {
    return version;
  }

  Instant getGrantedAt() {
    return grantedAt;
  }

  Instant getRevokedAt() {
    return revokedAt;
  }

  void setRevokedAt(Instant revokedAt) {
    this.revokedAt = revokedAt;
  }

  enum Type {
    TERMS,
    PRIVACY_POLICY,
    GUARDIAN_DECLARATION,
    MARKETING_EMAIL,
    BACKGROUND_CHECK_PROCESSING
  }
}
