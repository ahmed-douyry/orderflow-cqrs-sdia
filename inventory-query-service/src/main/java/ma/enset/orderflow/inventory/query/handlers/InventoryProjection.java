package ma.enset.orderflow.inventory.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.inventory.query.entities.*;
import ma.enset.orderflow.inventory.query.repositories.*;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ProcessingGroup("inventory-projection")
@Transactional
public class InventoryProjection {
  @org.springframework.context.annotation.Bean
  org.axonframework.eventhandling.ListenerInvocationErrorHandler projectionErrorHandler() {
    return org.axonframework.eventhandling.PropagatingErrorHandler.instance();
  }

  private final ProductRepository products;
  private final CategoryRepository categories;

  public InventoryProjection(ProductRepository products, CategoryRepository categories) {
    this.products = products;
    this.categories = categories;
  }

  @EventHandler
  public void on(CategoryCreated e) {
    Category c = new Category();
    c.id = e.id();
    c.name = e.name();
    c.description = e.description();
    categories.save(c);
  }

  @EventHandler
  public void on(ProductCreated e) {
    Product p = new Product();
    p.id = e.id();
    p.name = e.name();
    p.categoryId = e.categoryId();
    p.price = e.price();
    p.stock = e.stock();
    p.state = e.state();
    products.save(p);
  }

  @EventHandler
  public void on(StockChanged e) {
    Product p = products.findById(e.id()).orElseThrow();
    p.stock = e.stock();
    p.state = e.state();
    products.save(p);
  }

  @EventHandler
  public void on(ProductStateChanged e) {
    Product p = products.findById(e.id()).orElseThrow();
    p.state = e.state();
    products.save(p);
  }
}
