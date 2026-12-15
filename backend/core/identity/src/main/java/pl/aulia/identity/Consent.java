package pl.aulia.identity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "consents")
class Consent {

  @Id @GeneratedValue private UUID id;

  private UUID userId;

  @Enumerated(EnumType.STRING)
  private Type type;

  private String version;

  private Instant grantedAt;

  private Instant revokedAt;

  enum Type {
    TERMS,
    PRIVACY_POLICY,
    GUARDIAN_DECLARATION,
    MARKETING_EMAIL,
    BACKGROUND_CHECK_PROCESSING
  }
}
