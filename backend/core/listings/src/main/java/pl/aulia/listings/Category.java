package pl.aulia.listings;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "categories")
class Category {

  @Id @GeneratedValue private UUID id;

  private UUID parentId;

  private String name;

  private String slug;

  private String icon;

  private Integer sortOrder;

  private boolean active;
}
