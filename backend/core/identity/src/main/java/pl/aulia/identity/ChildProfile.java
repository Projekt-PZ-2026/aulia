package pl.aulia.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "child_profiles")
class ChildProfile {

  @Id @GeneratedValue private UUID id;

  @Column(nullable = false, length = 80)
  private String firstName;

  @Column(length = 80)
  private String lastName;

  @Column(nullable = false)
  private short birthYear;

  private Short birthMonth;

  private String notesForOrganizer;

  @Column(nullable = false, updatable = false)
  private UUID createdByUserId;

  @Column(nullable = false, updatable = false)
  private Instant createdAt;

  private Instant deletedAt;

  protected ChildProfile() {}

  ChildProfile(String firstName, short birthYear, UUID createdByUserId) {
    this.firstName = firstName;
    this.birthYear = birthYear;
    this.createdByUserId = createdByUserId;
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

  short getBirthYear() {
    return birthYear;
  }

  void setBirthYear(short birthYear) {
    this.birthYear = birthYear;
  }

  Short getBirthMonth() {
    return birthMonth;
  }

  void setBirthMonth(Short birthMonth) {
    this.birthMonth = birthMonth;
  }

  String getNotesForOrganizer() {
    return notesForOrganizer;
  }

  void setNotesForOrganizer(String notesForOrganizer) {
    this.notesForOrganizer = notesForOrganizer;
  }

  UUID getCreatedByUserId() {
    return createdByUserId;
  }

  Instant getCreatedAt() {
    return createdAt;
  }

  Instant getDeletedAt() {
    return deletedAt;
  }

  void setDeletedAt(Instant deletedAt) {
    this.deletedAt = deletedAt;
  }
}
