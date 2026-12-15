package pl.aulia.shared;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "addresses")
class Address {

  @Id @GeneratedValue private UUID id;

  private String street;

  private String buildingNo;

  private String postalCode;

  private String city;

  private String commune;

  private String county;

  private String voivodeship;

  private BigDecimal latitude;

  private BigDecimal longitude;

  private Instant createdAt;
}
