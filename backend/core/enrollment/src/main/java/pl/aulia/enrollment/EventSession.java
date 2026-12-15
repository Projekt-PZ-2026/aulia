package pl.aulia.enrollment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "event_sessions")
class EventSession {

  @Id @GeneratedValue private UUID id;

  private UUID eventId;

  private Instant startsAt;

  private Instant endsAt;

  private String note;

  private boolean cancelled;
}
