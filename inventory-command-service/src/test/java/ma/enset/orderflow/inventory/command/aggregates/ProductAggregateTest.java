package ma.enset.orderflow.inventory.command.aggregates;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.*;

class ProductAggregateTest {
  AggregateTestFixture<ProductAggregate> fixture =
      new AggregateTestFixture<>(ProductAggregate.class);
  ProductCreated initial =
      new ProductCreated(
          "p", "Clavier", "cat", new BigDecimal("250.00"), 4, ProductState.AVAILABLE);

  @Test
  void refusesNegativeStock() {
    fixture
        .given(initial)
        .when(new ChangeStock("p", -5))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void emptyStockChangesState() {
    fixture
        .given(initial)
        .when(new ChangeStock("p", -4))
        .expectEvents(new StockChanged("p", 0, ProductState.OUT_OF_STOCK));
  }

  @Test
  void replenishmentChangesState() {
    fixture
        .given(initial, new StockChanged("p", 0, ProductState.OUT_OF_STOCK))
        .when(new ChangeStock("p", 2))
        .expectEvents(new StockChanged("p", 2, ProductState.AVAILABLE));
  }

  @Test
  void refusesStockOverflow() {
    fixture
        .given(initial)
        .when(new ChangeStock("p", Integer.MAX_VALUE))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void discontinuationIsFinal() {
    fixture
        .given(initial, new ProductStateChanged("p", ProductState.DISCONTINUED))
        .when(new ChangeStock("p", 1))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void availableNeedsStock() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateProduct("p", "Clavier", "cat", BigDecimal.TEN, 0, ProductState.AVAILABLE))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }
}
