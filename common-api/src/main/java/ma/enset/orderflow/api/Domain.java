package ma.enset.orderflow.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Domain {
  private Domain() {}

  public enum ProductState {
    AVAILABLE,
    OUT_OF_STOCK,
    PRODUCTION,
    DISCONTINUED
  }

  public enum OrderStatus {
    CREATED,
    ACTIVATED,
    ABANDONED,
    PREPARING,
    SHIPPED,
    DELIVERED
  }

  public record CustomerView(String id, String name, String address, String email, String phone) {}

  public record CategoryView(String id, String name, String description) {}

  public record ProductView(
      String id, String name, String categoryId, BigDecimal price, int stock, ProductState state) {}

  public record OrderLine(
      String id,
      String productId,
      String productName,
      int quantity,
      BigDecimal unitPrice,
      BigDecimal discount) {
    public BigDecimal total() {
      return unitPrice
          .multiply(BigDecimal.valueOf(quantity))
          .multiply(BigDecimal.ONE.subtract(discount))
          .setScale(2, java.math.RoundingMode.HALF_UP);
    }
  }

  public record OrderView(
      String id,
      String customerId,
      String customerName,
      Instant createdAt,
      LocalDate deliveryDate,
      String deliveryAddress,
      OrderStatus status,
      List<OrderLine> lines,
      BigDecimal total) {}

  public record CreateCustomer(
      @TargetAggregateIdentifier String id,
      String name,
      String address,
      String email,
      String phone) {}

  public record UpdateCustomer(
      @TargetAggregateIdentifier String id,
      String name,
      String address,
      String email,
      String phone) {}

  public record CustomerCreated(
      String id, String name, String address, String email, String phone) {}

  public record CustomerUpdated(
      String id, String name, String address, String email, String phone) {}

  public record CreateCategory(
      @TargetAggregateIdentifier String id, String name, String description) {}

  public record CategoryCreated(String id, String name, String description) {}

  public record CreateProduct(
      @TargetAggregateIdentifier String id,
      String name,
      String categoryId,
      BigDecimal price,
      int stock,
      ProductState state) {}

  public record ProductCreated(
      String id, String name, String categoryId, BigDecimal price, int stock, ProductState state) {}

  public record ChangeStock(@TargetAggregateIdentifier String id, int delta) {}

  public record StockChanged(String id, int stock, ProductState state) {}

  public record ChangeProductState(@TargetAggregateIdentifier String id, ProductState state) {}

  public record ProductStateChanged(String id, ProductState state) {}

  public record CreateOrder(
      @TargetAggregateIdentifier String id,
      String customerId,
      String customerName,
      Instant createdAt,
      LocalDate deliveryDate,
      String deliveryAddress,
      List<OrderLine> lines) {}

  public record OrderCreated(
      String id,
      String customerId,
      String customerName,
      Instant createdAt,
      LocalDate deliveryDate,
      String deliveryAddress,
      List<OrderLine> lines,
      BigDecimal total) {}

  public record ChangeOrderStatus(@TargetAggregateIdentifier String id, OrderStatus status) {}

  public record OrderStatusChanged(String id, OrderStatus status) {}

  public record AllCustomers() {}

  public record Customers(List<CustomerView> items) {}

  public record CustomerById(String id) {}

  public record AllCategories() {}

  public record Categories(List<CategoryView> items) {}

  public record CategoryById(String id) {}

  public record AllProducts() {}

  public record Products(List<ProductView> items) {}

  public record ProductById(String id) {}

  public record AllOrders() {}

  public record Orders(List<OrderView> items) {}

  public record OrderById(String id) {}

  public record OrderMetric(String orderId, long timestamp, BigDecimal total) {}

  public record Accepted(String id) {}
}
