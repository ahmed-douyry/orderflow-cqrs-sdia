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
    return queries.query(new AllCategories(), Categories.class).join().items();
  }

  @GetMapping("/categories/{id}")
  public CategoryView category(@PathVariable String id) {
    CategoryView value = queries.query(new CategoryById(id), CategoryView.class).join();
    if (value == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return value;
  }

  @GetMapping("/products")
  public java.util.List<ProductView> products() {
    return queries.query(new AllProducts(), Products.class).join().items();
  }

  @GetMapping("/products/{id}")
  public ProductView product(@PathVariable String id) {
    ProductView value = queries.query(new ProductById(id), ProductView.class).join();
    if (value == null) throw new java.util.NoSuchElementException("Élément introuvable");
    return value;
  }
}
