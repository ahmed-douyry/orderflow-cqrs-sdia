package ma.enset.orderflow.order.query.controllers;

import ma.enset.orderflow.api.Domain.*;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/queries")
public class QueryController {
  private final QueryGateway queries;

  public QueryController(QueryGateway queries) {
    this.queries = queries;
  }

  @GetMapping("/orders")
  public java.util.List<OrderView> orders() {
    return queries.query(new AllOrders(), Orders.class).join().items();
  }

  @GetMapping("/orders/{id}")
  public OrderView order(@PathVariable String id) {
    OrderView value = queries.query(new OrderById(id), OrderView.class).join();
    if (value == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return value;
  }
}
