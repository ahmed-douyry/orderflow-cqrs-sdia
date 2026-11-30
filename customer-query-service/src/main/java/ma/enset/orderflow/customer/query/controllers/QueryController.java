package ma.enset.orderflow.customer.query.controllers;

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

  @GetMapping("/customers")
  public java.util.List<CustomerView> customers() {
    return queries
        .query(
            new AllCustomers(),
            org.axonframework.messaging.responsetypes.ResponseTypes.multipleInstancesOf(
                CustomerView.class))
        .join();
  }

  @GetMapping("/customers/{id}")
  public CustomerView customer(@PathVariable String id) {
    CustomerView v = queries.query(new CustomerById(id), CustomerView.class).join();
    if (v == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return v;
  }
}
