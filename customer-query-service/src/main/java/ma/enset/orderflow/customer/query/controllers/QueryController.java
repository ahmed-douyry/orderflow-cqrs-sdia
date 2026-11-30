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
    return queries.query(new AllCustomers(), Customers.class).join().items();
  }

  @GetMapping("/customers/{id}")
  public CustomerView customer(@PathVariable String id) {
    CustomerView value = queries.query(new CustomerById(id), CustomerView.class).join();
    if (value == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return value;
  }
}
