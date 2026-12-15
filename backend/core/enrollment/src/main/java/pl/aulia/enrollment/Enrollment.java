package pl.aulia.enrollment;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "enrollments")
class Enrollment {

  @Id @GeneratedValue private UUID id;

  private UUID eventId;

  @Enumerated(EnumType.STRING)
  private Type type;

  private UUID enrolledByUserId;

  private UUID childProfileId;

  private UUID schoolOrgId;

  private String groupLabel;

  private Short seats;

  private Short caretakersCount;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Integer waitlistPosition;

  @Enumerated(EnumType.STRING)
  private Attendance attendance;

  private Instant createdAt;

  private Instant updatedAt;

  enum Type {
    SELF,
    CHILD,
    SCHOOL_GROUP
  }

  enum Status {
    PENDING,
    CONFIRMED,
    WAITLISTED,
    REJECTED,
    CANCELLED
  }

  enum Attendance {
    UNKNOWN,
    PRESENT,
    ABSENT
  }
}
