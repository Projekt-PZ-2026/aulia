package pl.aulia.identity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "refresh_tokens")
class RefreshToken {

  @Id @GeneratedValue private UUID id;

  private UUID userId;

  @JdbcTypeCode(SqlTypes.CHAR)
  private String tokenHash;

  private String deviceName;

  private Instant expiresAt;

  private Instant revokedAt;

  private Instant createdAt;
}
