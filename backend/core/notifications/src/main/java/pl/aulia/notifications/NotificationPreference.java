package pl.aulia.notifications;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.UUID;

@Entity
@Table(name = "notification_preferences")
class NotificationPreference {

  @EmbeddedId private Id id;

  private boolean pushEnabled;

  private boolean emailEnabled;

  @Embeddable
  record Id(UUID userId, String type) implements Serializable {}
}
