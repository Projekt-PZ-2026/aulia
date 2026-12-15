package pl.aulia.analytics;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "analytics_daily")
class DailyMetric {

  @EmbeddedId private Id id;

  private Long value;

  @Embeddable
  record Id(LocalDate day, String metric, String dimension) implements Serializable {}
}
