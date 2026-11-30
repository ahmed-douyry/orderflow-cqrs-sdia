package ma.enset.orderflow.order.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.order.query.entities.*;
import ma.enset.orderflow.order.query.repositories.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class QueryHandlers {
  private final PurchaseOrderRepository purchaseOrders;

  public QueryHandlers(PurchaseOrderRepository purchaseOrders) {
    this.purchaseOrders = purchaseOrders;
  }

  @org.axonframework.queryhandling.QueryHandler
  public java.util.List<OrderView> all(AllOrders q) {
    return purchaseOrders.findAll(org.springframework.data.domain.Sort.by("id")).stream()
        .map(PurchaseOrder::view)
        .toList();
  }

  @org.axonframework.queryhandling.QueryHandler
  public OrderView one(OrderById q) {
    return purchaseOrders.findById(q.id()).map(PurchaseOrder::view).orElse(null);
  }
}
