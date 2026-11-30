package ma.enset.orderflow.order.query.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import ma.enset.orderflow.api.Domain.*;

@Entity
@Table(name = "order_purchaseorder")
public class PurchaseOrder {
  @Id public String id;
  public String customerId;
  public String customerName;
  public Instant createdAt;
  public LocalDate deliveryDate;

  @Column(length = 1000)
  public String deliveryAddress;

  @Enumerated(EnumType.STRING)
  public OrderStatus status;

  @Convert(converter = LinesConverter.class)
  @Column(name = "order_lines", columnDefinition = "TEXT")
  public List<OrderLine> lines;

  @Column(precision = 18, scale = 2)
  public BigDecimal total;

  public PurchaseOrder() {}

  public OrderView view() {
    return new OrderView(
        id,
        customerId,
        customerName,
        createdAt,
        deliveryDate,
        deliveryAddress,
        status,
        lines,
        total);
  }
}
