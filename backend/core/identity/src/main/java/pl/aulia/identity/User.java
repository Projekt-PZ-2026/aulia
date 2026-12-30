package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
class User {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 254)
  private String email;

  @Column(nullable = false, length = 255)
  private String passwordHash;

  @Column(nullable = false, length = 80)
  private String firstName;

  @Column(nullable = false, length = 80)
  private String lastName;

  @Column(length = 80)
  private String displayName;

  @Column(nullable = false)
  private LocalDate birthDate;

  @Column(length = 20)
  private String phone;

  private String bio;

  private UUID avatarFileId;

  @Column(length = 100)
  private String city;

  @Column(precision = 5, scale = 2)
  private BigDecimal defaultAreaLat;

  @Column(precision = 5, scale = 2)
  private BigDecimal defaultAreaLon;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private PlatformRole platformRole = PlatformRole.USER;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 16)
  private Status status = Status.PENDING_EMAIL;

  private Instant emailVerifiedAt;

  private byte[] totpSecretEnc;

  @Column(nullable = false)
  private boolean totpEnabled;

  private Instant lastLoginAt;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  @Column(nullable = false)
  private Instant updatedAt;

  private Instant deletedAt;

  protected User() {}

  User(String email, String passwordHash, String firstName, String lastName, LocalDate birthDate) {
    this.email = email;
    this.passwordHash = passwordHash;
    this.firstName = firstName;
    this.lastName = lastName;
    this.birthDate = birthDate;
  }

  @PrePersist
  void onCreate() {
    Instant now = Instant.now();
    if (createdAt == null) {
      createdAt = now;
    }
    if (updatedAt == null) {
      updatedAt = createdAt;
    }
    if (platformRole == null) {
      platformRole = PlatformRole.USER;
    }
    if (status == null) {
      status = Status.PENDING_EMAIL;
    }
  }

  @PreUpdate
  void onUpdate() {
    updatedAt = Instant.now();
  }

  UUID getId() {
    return id;
  }

  String getEmail() {
    return email;
  }

  void setEmail(String email) {
    this.email = email;
  }

  String getPasswordHash() {
    return passwordHash;
  }

  void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  String getFirstName() {
    return firstName;
  }

  void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  String getLastName() {
    return lastName;
  }

  void setLastName(String lastName) {
    this.lastName = lastName;
  }

  String getDisplayName() {
    return displayName;
  }

  void setDisplayName(String displayName) {
    this.displayName = displayName;
  }

  LocalDate getBirthDate() {
    return birthDate;
  }

  void setBirthDate(LocalDate birthDate) {
    this.birthDate = birthDate;
  }

  String getPhone() {
    return phone;
  }

  void setPhone(String phone) {
    this.phone = phone;
  }

  String getBio() {
    return bio;
  }

  void setBio(String bio) {
    this.bio = bio;
  }

  UUID getAvatarFileId() {
    return avatarFileId;
  }

  void setAvatarFileId(UUID avatarFileId) {
    this.avatarFileId = avatarFileId;
  }

  String getCity() {
    return city;
  }

  void setCity(String city) {
    this.city = city;
  }

  BigDecimal getDefaultAreaLat() {
    return defaultAreaLat;
  }

  void setDefaultAreaLat(BigDecimal defaultAreaLat) {
    this.defaultAreaLat = defaultAreaLat;
  }

  BigDecimal getDefaultAreaLon() {
    return defaultAreaLon;
  }

  void setDefaultAreaLon(BigDecimal defaultAreaLon) {
    this.defaultAreaLon = defaultAreaLon;
  }

  PlatformRole getPlatformRole() {
    return platformRole;
  }

  void setPlatformRole(PlatformRole platformRole) {
    this.platformRole = platformRole;
  }

  Status getStatus() {
    return status;
  }

  void setStatus(Status status) {
    this.status = status;
  }

  Instant getEmailVerifiedAt() {
    return emailVerifiedAt;
  }

  void setEmailVerifiedAt(Instant emailVerifiedAt) {
    this.emailVerifiedAt = emailVerifiedAt;
  }

  byte[] getTotpSecretEnc() {
    return totpSecretEnc;
  }

  void setTotpSecretEnc(byte[] totpSecretEnc) {
    this.totpSecretEnc = totpSecretEnc;
  }

  boolean isTotpEnabled() {
    return totpEnabled;
  }

  void setTotpEnabled(boolean totpEnabled) {
    this.totpEnabled = totpEnabled;
  }

  Instant getLastLoginAt() {
    return lastLoginAt;
  }

  void setLastLoginAt(Instant lastLoginAt) {
    this.lastLoginAt = lastLoginAt;
  }

  Instant getCreatedAt() {
    return createdAt;
  }

  Instant getUpdatedAt() {
    return updatedAt;
  }

  Instant getDeletedAt() {
    return deletedAt;
  }

  void setDeletedAt(Instant deletedAt) {
    this.deletedAt = deletedAt;
  }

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
