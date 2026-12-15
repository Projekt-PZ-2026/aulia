package pl.aulia.listings;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "request_applications")
class RequestApplication {

  @Id @GeneratedValue private UUID id;

  private UUID requestListingId;

  private UUID applicantUserId;

  private UUID applicantOrgId;

  private String message;

  private String proposedPriceText;

  private String contactText;

  @Enumerated(EnumType.STRING)
  private Status status;

  private UUID decidedBy;

  private Instant decidedAt;

  private Instant createdAt;

  enum Status {
    SUBMITTED,
    SHORTLISTED,
    ACCEPTED,
    REJECTED,
    WITHDRAWN
  }
}
