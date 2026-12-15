package pl.aulia.listings;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "school_request_details")
class SchoolRequestDetails {

  @Id private UUID listingId;

  private String targetClasses;

  private Short participantsEstimate;

  private LocalDate expectedStart;

  private LocalDate expectedEnd;

  private String scheduleText;

  private String budgetText;

  private String requirements;

  private boolean requiresBackgroundCheck;

  private LocalDate applicationDeadline;
}
