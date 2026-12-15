package pl.aulia.reviews;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reviews")
class Review {

  @Id @GeneratedValue private UUID id;

  private UUID authorUserId;

  @Enumerated(EnumType.STRING)
  private BasisType basisType;

  private UUID enrollmentId;

  private UUID engagementId;

  private UUID applicationId;

  private UUID subjectUserId;

  private UUID subjectOrgId;

  private UUID eventId;

  private Short rating;

  private String content;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant createdAt;

  private Instant editedAt;

  enum BasisType {
    ENROLLMENT,
    ENGAGEMENT,
    SCHOOL_COLLAB
  }

  enum Status {
    VISIBLE,
    HIDDEN,
    REMOVED
  }
}
