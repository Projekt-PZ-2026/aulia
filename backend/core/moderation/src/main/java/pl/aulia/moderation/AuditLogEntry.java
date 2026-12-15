package pl.aulia.moderation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "audit_log")
class AuditLogEntry {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private UUID actorUserId;

  private UUID organizationId;

  private String action;

  private String entityType;

  private UUID entityId;

  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> metadata;

  @JdbcTypeCode(SqlTypes.CHAR)
  private String ipHash;

  private Instant createdAt;
}
