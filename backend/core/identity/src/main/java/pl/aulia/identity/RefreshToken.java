package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "refresh_tokens")
class RefreshToken {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, updatable = false)
  private UUID userId;

  @JdbcTypeCode(SqlTypes.CHAR)
  @Column(nullable = false, updatable = false, unique = true, length = 64)
  private String tokenHash;

  @Column(length = 100)
  private String deviceName;

  @Column(nullable = false, updatable = false)
  private Instant expiresAt;

  private Instant revokedAt;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  protected RefreshToken() {}

  RefreshToken(UUID userId, String tokenHash, String deviceName, Instant expiresAt) {
    this.userId = userId;
    this.tokenHash = tokenHash;
    this.deviceName = deviceName;
    this.expiresAt = expiresAt;
  }

  @PrePersist
  void onCreate() {
    if (createdAt == null) {
      createdAt = Instant.now();
    }
  }

  UUID getId() {
    return id;
  }

  UUID getUserId() {
    return userId;
  }

  String getTokenHash() {
    return tokenHash;
  }

  String getDeviceName() {
    return deviceName;
  }

  void setDeviceName(String deviceName) {
    this.deviceName = deviceName;
  }

  Instant getExpiresAt() {
    return expiresAt;
  }

  Instant getRevokedAt() {
    return revokedAt;
  }

  void setRevokedAt(Instant revokedAt) {
    this.revokedAt = revokedAt;
  }

  Instant getCreatedAt() {
    return createdAt;
  }
}
