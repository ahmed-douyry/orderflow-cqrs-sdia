package ma.enset.orderflow.order.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.order.query.entities.*;
import ma.enset.orderflow.order.query.repositories.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class QueryHandlers {
  private final PurchaseOrderRepository orders;

  public QueryHandlers(PurchaseOrderRepository orders) {
    this.orders = orders;
  }

  @org.axonframework.queryhandling.QueryHandler
  public Orders all(AllOrders q) {
    return new Orders(
        orders.findAll(org.springframework.data.domain.Sort.by("id")).stream()
            .map(PurchaseOrder::view)
            .toList());
  }

  @org.axonframework.queryhandling.QueryHandler
  public OrderView one(OrderById q) {
    return orders.findById(q.id()).map(PurchaseOrder::view).orElse(null);
  }
}
