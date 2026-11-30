package ma.enset.orderflow.order.query;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import ma.enset.orderflow.api.Domain.*;
import ma.enset.orderflow.order.query.handlers.OrderProjection;
import ma.enset.orderflow.order.query.repositories.*;
import org.axonframework.eventhandling.ReplayStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest(properties = {"spring.config.import=", "eureka.client.enabled=false"})
@Import(OrderProjection.class)
class OrderProjectionTest {
  @Autowired OrderProjection projection;
  @Autowired PurchaseOrderRepository orders;
  @Autowired OutboxRepository outbox;

  OrderCreated event(String id) {
    return new OrderCreated(
        id,
        "c",
        "Ahmed",
        Instant.now(),
        LocalDate.now().plusDays(2),
        "Casa",
        List.of(new OrderLine("l", "p", "P", 2, BigDecimal.TEN, BigDecimal.ZERO)),
        new BigDecimal("20.00"));
  }

  @Test
  void persistsOrderLinesAndOutboxAtomically() {
    var e = event("o");
    projection.on(e, ReplayStatus.REGULAR);
    projection.on(e, ReplayStatus.REGULAR);
    assertEquals(1, outbox.count());
    assertEquals(2, orders.findById("o").orElseThrow().view().lines().getFirst().quantity());
  }

  @Test
  void replayDoesNotRepublishHistoricalOrders() {
    projection.on(event("replay"), ReplayStatus.REPLAY);
    assertEquals(0, outbox.count());
    assertEquals(1, orders.count());
  }
}
