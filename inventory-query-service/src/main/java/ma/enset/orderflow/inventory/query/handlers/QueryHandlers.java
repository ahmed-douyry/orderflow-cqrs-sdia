package ma.enset.orderflow.inventory.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.inventory.query.entities.*;
import ma.enset.orderflow.inventory.query.repositories.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class QueryHandlers {
  private final CategoryRepository categorys;
  private final ProductRepository products;

  public QueryHandlers(CategoryRepository categorys, ProductRepository products) {
    this.categorys = categorys;
    this.products = products;
  }

  @org.axonframework.queryhandling.QueryHandler
  public java.util.List<CategoryView> all(AllCategories q) {
    return categorys.findAll(org.springframework.data.domain.Sort.by("id")).stream()
        .map(Category::view)
        .toList();
  }

  @org.axonframework.queryhandling.QueryHandler
  public CategoryView one(CategoryById q) {
    return categorys.findById(q.id()).map(Category::view).orElse(null);
  }

  @org.axonframework.queryhandling.QueryHandler
  public java.util.List<ProductView> all(AllProducts q) {
    return products.findAll(org.springframework.data.domain.Sort.by("id")).stream()
        .map(Product::view)
        .toList();
  }

  @org.axonframework.queryhandling.QueryHandler
  public ProductView one(ProductById q) {
    return products.findById(q.id()).map(Product::view).orElse(null);
  }
}
