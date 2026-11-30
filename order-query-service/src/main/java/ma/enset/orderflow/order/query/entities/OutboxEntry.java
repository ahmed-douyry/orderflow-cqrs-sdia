package ma.enset.orderflow.order.query.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class OutboxEntry {
  @Id public String id;
  public long occurredAt;

  @Column(precision = 18, scale = 2)
  public BigDecimal total;

  public boolean sent;

  protected OutboxEntry() {}

  public OutboxEntry(String id, long occurredAt, BigDecimal total) {
    this.id = id;
    this.occurredAt = occurredAt;
    this.total = total;
  }
}
