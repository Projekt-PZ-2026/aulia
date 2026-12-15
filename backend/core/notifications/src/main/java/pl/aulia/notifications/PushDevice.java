package pl.aulia.notifications;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "push_devices")
class PushDevice {

  @Id @GeneratedValue private UUID id;

  private UUID userId;

  @Enumerated(EnumType.STRING)
  private Platform platform;

  private String token;

  private Instant createdAt;

  private Instant lastSeenAt;

  enum Platform {
    ANDROID,
    IOS,
    WEB
  }
}
