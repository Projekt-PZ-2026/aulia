package pl.aulia.notifications;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "notifications")
class Notification {

  @Id @GeneratedValue private UUID id;

  private UUID userId;

  private String type;

  @JdbcTypeCode(SqlTypes.JSON)
  private Map<String, Object> payload;

  private Instant readAt;

  private Instant createdAt;
}
