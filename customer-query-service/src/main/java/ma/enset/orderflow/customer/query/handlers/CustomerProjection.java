package ma.enset.orderflow.customer.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.customer.query.entities.Customer;
import ma.enset.orderflow.customer.query.repositories.CustomerRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("customer-projection")
@Transactional
public class CustomerProjection {
  @org.springframework.context.annotation.Bean
  org.axonframework.eventhandling.ListenerInvocationErrorHandler projectionErrorHandler() {
    return org.axonframework.eventhandling.PropagatingErrorHandler.instance();
  }

  private final CustomerRepository repo;

  public CustomerProjection(CustomerRepository repo) {
    this.repo = repo;
  }

  @EventHandler
  public void on(CustomerCreated e) {
    save(e.id(), e.name(), e.address(), e.email(), e.phone());
  }

  @EventHandler
  public void on(CustomerUpdated e) {
    save(e.id(), e.name(), e.address(), e.email(), e.phone());
  }

  private void save(String id, String name, String address, String email, String phone) {
    Customer c = new Customer();
    c.id = id;
    c.name = name;
    c.address = address;
    c.email = email;
    c.phone = phone;
    repo.save(c);
  }
}
