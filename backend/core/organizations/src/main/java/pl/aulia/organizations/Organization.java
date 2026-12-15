package pl.aulia.organizations;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organizations")
class Organization {

  @Id @GeneratedValue private UUID id;

  @Enumerated(EnumType.STRING)
  private Type type;

  @Enumerated(EnumType.STRING)
  private SchoolKind schoolKind;

  private String name;

  private String slug;

  private String description;

  private UUID logoFileId;

  private String rspoNumber;

  private String krs;

  private String nip;

  private String regon;

  private String website;

  private String contactEmail;

  private String contactPhone;

  private UUID addressId;

  @Enumerated(EnumType.STRING)
  private Status status;

  private Instant verifiedAt;

  private UUID verifiedBy;

  private Instant createdAt;

  private Instant updatedAt;

  enum Type {
    SCHOOL,
    COMPANY,
    UNIVERSITY
  }

  enum SchoolKind {
    PRIMARY,
    HIGH_SCHOOL,
    TECHNICAL,
    VOCATIONAL,
    OTHER
  }

  enum Status {
    PENDING,
    VERIFIED,
    REJECTED,
    SUSPENDED
  }
}
