package ma.enset.orderflow.inventory.command.aggregates;

import static ma.enset.orderflow.api.Rules.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class ProductAggregate {
  @AggregateIdentifier private String id;
  private int stock;
  private ProductState state;

  protected ProductAggregate() {}

  @CommandHandler
  public ProductAggregate(CreateProduct c) {
    text(c.name(), "Nom");
    text(c.categoryId(), "Catégorie");
    positive(c.price(), "Prix");
    require(c.name().length() <= 200, "Nom trop long");
    require(
        c.price().scale() <= 2 && c.price().precision() <= 14,
        "Prix invalide (2 décimales maximum)");
    require(c.stock() >= 0, "Stock négatif");
    require(c.state() != null, "État obligatoire");
    require(
        c.state() != ProductState.AVAILABLE || c.stock() > 0,
        "Un produit disponible doit avoir du stock");
    require(
        c.state() != ProductState.OUT_OF_STOCK || c.stock() == 0,
        "Un produit en rupture doit avoir un stock nul");
    apply(new ProductCreated(c.id(), c.name(), c.categoryId(), c.price(), c.stock(), c.state()));
  }

  @CommandHandler
  public void handle(ChangeStock c) {
    require(state != ProductState.DISCONTINUED, "Produit abandonné");
    long next = (long) stock + c.delta();
    require(next >= 0 && next <= Integer.MAX_VALUE, "Stock insuffisant ou dépassement");
    require(c.delta() != 0, "Variation nulle");
    ProductState nextState =
        next == 0
            ? ProductState.OUT_OF_STOCK
            : state == ProductState.OUT_OF_STOCK ? ProductState.AVAILABLE : state;
    apply(new StockChanged(id, (int) next, nextState));
  }

  @CommandHandler
  public void handle(ChangeProductState c) {
    require(c.state() != null && c.state() != state, "État invalide ou inchangé");
    require(state != ProductState.DISCONTINUED, "Abandon définitif");
    require(c.state() != ProductState.AVAILABLE || stock > 0, "Stock nul");
    require(c.state() != ProductState.OUT_OF_STOCK || stock == 0, "Stock non nul");
    apply(new ProductStateChanged(id, c.state()));
  }

  @EventSourcingHandler
  public void on(ProductCreated e) {
    id = e.id();
    stock = e.stock();
    state = e.state();
  }

  @EventSourcingHandler
  public void on(StockChanged e) {
    stock = e.stock();
    state = e.state();
  }

  @EventSourcingHandler
  public void on(ProductStateChanged e) {
    state = e.state();
  }
}
