package ma.enset.orderflow.order.command.aggregates;

import static ma.enset.orderflow.api.Rules.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class OrderAggregate {
  @AggregateIdentifier private String id;
  private OrderStatus status;

  protected OrderAggregate() {}

  @CommandHandler
  public OrderAggregate(CreateOrder c) {
    text(c.customerId(), "Client");
    text(c.deliveryAddress(), "Adresse de livraison");
    require(c.deliveryAddress().length() <= 500, "Adresse trop longue");
    require(c.createdAt() != null && c.deliveryDate() != null, "Dates obligatoires");
    require(
        !c.deliveryDate().isBefore(c.createdAt().atZone(ZoneOffset.UTC).toLocalDate()),
        "Livraison antérieure à la commande");
    require(
        c.lines() != null && !c.lines().isEmpty() && c.lines().size() <= 100,
        "Il faut entre 1 et 100 lignes");
    Set<String> products = new HashSet<>();
    BigDecimal total = BigDecimal.ZERO;
    for (OrderLine line : c.lines()) {
      text(line.productId(), "Produit");
      require(products.add(line.productId()), "Produit présent plusieurs fois");
      require(line.quantity() > 0, "Quantité positive obligatoire");
      positive(line.unitPrice(), "Prix");
      require(
          line.discount() != null
              && line.discount().signum() >= 0
              && line.discount().compareTo(BigDecimal.ONE) <= 0,
          "Remise entre 0 et 1");
      total = total.add(line.total());
    }
    require(total.precision() <= 18, "Total trop élevé");
    apply(
        new OrderCreated(
            c.id(),
            c.customerId(),
            c.customerName(),
            c.createdAt(),
            c.deliveryDate(),
            c.deliveryAddress(),
            List.copyOf(c.lines()),
            total.setScale(2)));
  }

  @CommandHandler
  public void handle(ChangeOrderStatus c) {
    boolean valid =
        c.status() != null
            && switch (status) {
              case CREATED ->
                  c.status() == OrderStatus.ACTIVATED || c.status() == OrderStatus.ABANDONED;
              case ACTIVATED ->
                  c.status() == OrderStatus.PREPARING || c.status() == OrderStatus.ABANDONED;
              case PREPARING ->
                  c.status() == OrderStatus.SHIPPED || c.status() == OrderStatus.ABANDONED;
              case SHIPPED -> c.status() == OrderStatus.DELIVERED;
              case DELIVERED, ABANDONED -> false;
            };
    require(valid, "Transition de statut interdite");
    apply(new OrderStatusChanged(id, c.status()));
  }

  @EventSourcingHandler
  public void on(OrderCreated e) {
    id = e.id();
    status = OrderStatus.CREATED;
  }

  @EventSourcingHandler
  public void on(OrderStatusChanged e) {
    status = e.status();
  }
}
