package ma.enset.orderflow.inventory.query.handlers;

import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.inventory.query.entities.*;
import ma.enset.orderflow.inventory.query.repositories.*;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(readOnly = true)
public class QueryHandlers {
  private final CategoryRepository categories;
  private final ProductRepository products;

  public QueryHandlers(CategoryRepository categories, ProductRepository products) {
    this.categories = categories;
    this.products = products;
  }

  @org.axonframework.queryhandling.QueryHandler
  public Categories all(AllCategories q) {
    return new Categories(
        categories.findAll(org.springframework.data.domain.Sort.by("id")).stream()
            .map(Category::view)
            .toList());
  }

  @org.axonframework.queryhandling.QueryHandler
  public CategoryView one(CategoryById q) {
    return categories.findById(q.id()).map(Category::view).orElse(null);
  }

  @org.axonframework.queryhandling.QueryHandler
  public Products all(AllProducts q) {
    return new Products(
        products.findAll(org.springframework.data.domain.Sort.by("id")).stream()
            .map(Product::view)
            .toList());
  }

  @org.axonframework.queryhandling.QueryHandler
  public ProductView one(ProductById q) {
    return products.findById(q.id()).map(Product::view).orElse(null);
  }
}
