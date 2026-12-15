package pl.aulia.identity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
class User {

  @Id @GeneratedValue private UUID id;

  private String email;

  private String passwordHash;

  private String firstName;

  private String lastName;

  private String displayName;

  private LocalDate birthDate;

  private String phone;

  private String bio;

  private UUID avatarFileId;

  private String city;

  private BigDecimal defaultAreaLat;

  private BigDecimal defaultAreaLon;

  @Enumerated(EnumType.STRING)
  private PlatformRole platformRole;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant emailVerifiedAt;

  private byte[] totpSecretEnc;

  private boolean totpEnabled;

  private Instant lastLoginAt;

  private Instant createdAt;

  private Instant updatedAt;

  private Instant deletedAt;

  enum PlatformRole {
    USER,
    MODERATOR,
    ADMIN
  }

  enum Status {
    PENDING_EMAIL,
    ACTIVE,
    SUSPENDED,
    BANNED,
    DELETED
  }
}
