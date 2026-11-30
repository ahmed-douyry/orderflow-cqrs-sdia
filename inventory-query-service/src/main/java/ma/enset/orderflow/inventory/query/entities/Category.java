package ma.enset.orderflow.inventory.query.entities;

import jakarta.persistence.*;
import java.time.*;
import ma.enset.orderflow.api.Domain.*;

@Entity
@Table(name = "inventory_category")
public class Category {
  @Id public String id;
  public String name;

  @Column(length = 1000)
  public String description;

  public Category() {}

  public CategoryView view() {
    return new CategoryView(id, name, description);
  }
}
