package ma.enset.orderflow.customer.command.aggregates;

import static ma.enset.orderflow.api.Rules.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CustomerAggregate {
  @AggregateIdentifier private String id;

  protected CustomerAggregate() {}

  @CommandHandler
  public CustomerAggregate(CreateCustomer c) {
    validate(c.name(), c.address(), c.email(), c.phone());
    apply(new CustomerCreated(c.id(), c.name(), c.address(), c.email(), c.phone()));
  }

  @CommandHandler
  public void handle(UpdateCustomer c) {
    validate(c.name(), c.address(), c.email(), c.phone());
    apply(new CustomerUpdated(c.id(), c.name(), c.address(), c.email(), c.phone()));
  }

  private static void validate(String name, String address, String email, String phone) {
    text(name, "Nom");
    text(address, "Adresse");
    text(phone, "Téléphone");
    require(email != null && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"), "Email invalide");
    require(
        name.length() <= 200
            && address.length() <= 500
            && phone.length() <= 50
            && email.length() <= 254,
        "Champ trop long");
  }

  @EventSourcingHandler
  public void on(CustomerCreated e) {
    id = e.id();
  }
}
