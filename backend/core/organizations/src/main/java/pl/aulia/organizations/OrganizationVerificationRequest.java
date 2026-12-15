package pl.aulia.organizations;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "organization_verification_requests")
class OrganizationVerificationRequest {

  @Id @GeneratedValue private UUID id;

  private UUID organizationId;

  private UUID requestedBy;

  private String requesterTitle;

  private UUID proofFileId;

  private String note;

  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> registrySnapshot;

  @Enumerated(EnumType.STRING)
  private Status status;

  private UUID reviewedBy;

  private Instant reviewedAt;

  private String decisionNote;

  private Instant createdAt;

  enum Status {
    PENDING,
    APPROVED,
    REJECTED,
    NEEDS_INFO
  }
}
