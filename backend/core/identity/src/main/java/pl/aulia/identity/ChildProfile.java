package pl.aulia.identity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "child_profiles")
class ChildProfile {

  @Id @GeneratedValue private UUID id;

  private String firstName;

  private String lastName;

  private Short birthYear;

  private Short birthMonth;

  private String notesForOrganizer;

  private UUID createdByUserId;

  private Instant createdAt;

  private Instant deletedAt;
}
