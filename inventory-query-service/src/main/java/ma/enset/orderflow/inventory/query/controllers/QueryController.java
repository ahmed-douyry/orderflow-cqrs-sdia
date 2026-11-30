package ma.enset.orderflow.inventory.query.controllers;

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

  @GetMapping("/categories")
  public java.util.List<CategoryView> categories() {
    return queries
        .query(
            new AllCategories(),
            org.axonframework.messaging.responsetypes.ResponseTypes.multipleInstancesOf(
                CategoryView.class))
        .join();
  }

  @GetMapping("/categories/{id}")
  public CategoryView category(@PathVariable String id) {
    CategoryView v = queries.query(new CategoryById(id), CategoryView.class).join();
    if (v == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return v;
  }

  @GetMapping("/products")
  public java.util.List<ProductView> products() {
    return queries
        .query(
            new AllProducts(),
            org.axonframework.messaging.responsetypes.ResponseTypes.multipleInstancesOf(
                ProductView.class))
        .join();
  }

  @GetMapping("/products/{id}")
  public ProductView product(@PathVariable String id) {
    ProductView v = queries.query(new ProductById(id), ProductView.class).join();
    if (v == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return v;
  }
}
