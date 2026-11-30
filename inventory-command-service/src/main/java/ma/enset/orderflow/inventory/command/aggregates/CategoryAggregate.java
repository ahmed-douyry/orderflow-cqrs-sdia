package ma.enset.orderflow.inventory.command.aggregates;

import static ma.enset.orderflow.api.Rules.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class CategoryAggregate {
  @AggregateIdentifier private String id;

  protected CategoryAggregate() {}

  @CommandHandler
  public CategoryAggregate(CreateCategory c) {
    text(c.name(), "Nom");
    text(c.description(), "Description");
    require(c.name().length() <= 200 && c.description().length() <= 1000, "Champ trop long");
    apply(new CategoryCreated(c.id(), c.name(), c.description()));
  }

  @EventSourcingHandler
  public void on(CategoryCreated e) {
    id = e.id();
  }
}
