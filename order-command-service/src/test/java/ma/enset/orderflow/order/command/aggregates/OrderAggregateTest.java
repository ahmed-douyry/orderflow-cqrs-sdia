package ma.enset.orderflow.order.command.aggregates;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.*;

class OrderAggregateTest {
  AggregateTestFixture<OrderAggregate> fixture = new AggregateTestFixture<>(OrderAggregate.class);
  Instant time = Instant.parse("2026-11-30T15:00:00Z");
  LocalDate date = LocalDate.of(2026, 12, 2);
  OrderLine line =
      new OrderLine("l", "p", "Clavier", 3, new BigDecimal("100.00"), new BigDecimal("0.10"));
  OrderCreated initial =
      new OrderCreated(
          "o", "c", "Ahmed", time, date, "Casa", List.of(line), new BigDecimal("270.00"));

  @Test
  void computesDiscountedTotal() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateOrder("o", "c", "Ahmed", time, date, "Casa", List.of(line)))
        .expectEvents(initial);
  }

  @Test
  void refusesEmptyOrder() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateOrder("o", "c", "Ahmed", time, date, "Casa", List.of()))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void refusesRepeatedProducts() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateOrder("o", "c", "Ahmed", time, date, "Casa", List.of(line, line)))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void refusesInvalidDiscount() {
    var l = new OrderLine("l", "p", "P", 1, BigDecimal.TEN, new BigDecimal("1.1"));
    fixture
        .givenNoPriorActivity()
        .when(new CreateOrder("o", "c", "Ahmed", time, date, "Casa", List.of(l)))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void refusesPastDelivery() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateOrder("o", "c", "Ahmed", time, date.minusDays(20), "Casa", List.of(line)))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void cannotSkipLifecycle() {
    fixture
        .given(initial)
        .when(new ChangeOrderStatus("o", OrderStatus.DELIVERED))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void activatesOrder() {
    fixture
        .given(initial)
        .when(new ChangeOrderStatus("o", OrderStatus.ACTIVATED))
        .expectEvents(new OrderStatusChanged("o", OrderStatus.ACTIVATED));
  }

  @Test
  void deliveredIsTerminal() {
    fixture
        .given(initial, new OrderStatusChanged("o", OrderStatus.DELIVERED))
        .when(new ChangeOrderStatus("o", OrderStatus.ABANDONED))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void shippedCannotBeAbandoned() {
    fixture
        .given(initial, new OrderStatusChanged("o", OrderStatus.SHIPPED))
        .when(new ChangeOrderStatus("o", OrderStatus.ABANDONED))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }
}
