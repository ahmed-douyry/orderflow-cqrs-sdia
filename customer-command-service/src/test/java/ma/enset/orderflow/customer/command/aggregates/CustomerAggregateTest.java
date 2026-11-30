package ma.enset.orderflow.customer.command.aggregates;

import java.time.*;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.*;

class CustomerAggregateTest {
  AggregateTestFixture<CustomerAggregate> fixture =
      new AggregateTestFixture<>(CustomerAggregate.class);

  @Test
  void createsCustomer() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateCustomer("c", "Ahmed", "Casa", "a@b.ma", "0600000000"))
        .expectEvents(new CustomerCreated("c", "Ahmed", "Casa", "a@b.ma", "0600000000"));
  }

  @Test
  void refusesInvalidEmail() {
    fixture
        .givenNoPriorActivity()
        .when(new CreateCustomer("c", "Ahmed", "Casa", "bad", "06"))
        .expectException(ma.enset.orderflow.api.DomainViolation.class);
  }

  @Test
  void updatesExistingCustomer() {
    fixture
        .given(new CustomerCreated("c", "Ahmed", "Casa", "a@b.ma", "06"))
        .when(new UpdateCustomer("c", "Ahmed D", "Rabat", "d@b.ma", "07"))
        .expectEvents(new CustomerUpdated("c", "Ahmed D", "Rabat", "d@b.ma", "07"));
  }
}
