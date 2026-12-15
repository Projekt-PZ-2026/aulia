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
@Table(name = "events")
class Event {

  @Id @GeneratedValue private UUID id;

  private UUID listingId;

  private UUID sourceApplicationId;

  private UUID organizerOrgId;

  private UUID organizerUserId;

  private UUID leadUserId;

  private UUID hostSchoolOrgId;

  private String title;

  @Enumerated(EnumType.STRING)
  private LocationType locationType;

  private UUID addressId;

  private Integer capacity;

  private boolean allowIndividual;

  private boolean allowGroup;

  private Short maxGroupSize;

  private boolean requiresApproval;

  private Short minAge;

  private Short maxAge;

  private Instant enrollmentOpensAt;

  private Instant enrollmentClosesAt;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant createdAt;

  private Instant updatedAt;

  enum LocationType {
    OUTSIDE_SCHOOL,
    IN_SCHOOL,
    ONLINE
  }

  enum Status {
    SCHEDULED,
    ONGOING,
    FINISHED,
    CANCELLED
  }
}
