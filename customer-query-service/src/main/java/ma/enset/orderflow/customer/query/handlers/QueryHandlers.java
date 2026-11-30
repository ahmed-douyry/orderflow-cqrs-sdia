package ma.enset.orderflow.customer.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.customer.query.entities.*;
import ma.enset.orderflow.customer.query.repositories.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class QueryHandlers {
  private final CustomerRepository customers;

  public QueryHandlers(CustomerRepository customers) {
    this.customers = customers;
  }

  @org.axonframework.queryhandling.QueryHandler
  public Customers all(AllCustomers q) {
    return new Customers(
        customers.findAll(org.springframework.data.domain.Sort.by("id")).stream()
            .map(Customer::view)
            .toList());
  }

  @org.axonframework.queryhandling.QueryHandler
  public CustomerView one(CustomerById q) {
    return customers.findById(q.id()).map(Customer::view).orElse(null);
  }
}
