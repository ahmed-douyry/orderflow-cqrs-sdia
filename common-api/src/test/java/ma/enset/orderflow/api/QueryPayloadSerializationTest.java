package ma.enset.orderflow.api;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.serialization.json.JacksonSerializer;
import org.junit.jupiter.api.Test;

class QueryPayloadSerializationTest {
  private final JacksonSerializer serializer =
      JacksonSerializer.builder()
          .objectMapper(new ObjectMapper().registerModule(new JavaTimeModule()))
          .build();

  private <T> T roundTrip(T payload) {
    return serializer.deserialize(serializer.serialize(payload, byte[].class));
  }

  @Test
  void customerListsKeepTheirRecordType() {
    var result =
        roundTrip(new Customers(List.of(new CustomerView("c", "Ahmed", "Casa", "a@b.ma", "06"))));
    assertEquals("Ahmed", result.items().getFirst().name());
  }

  @Test
  void categoryListsKeepTheirRecordType() {
    var result =
        roundTrip(new Categories(List.of(new CategoryView("cat", "Informatique", "Matériel"))));
    assertEquals("Informatique", result.items().getFirst().name());
  }

  @Test
  void productListsKeepDecimalPricesAndEnums() {
    var result =
        roundTrip(
            new Products(
                List.of(
                    new ProductView(
                        "p",
                        "Clavier",
                        "cat",
                        new BigDecimal("10.50"),
                        3,
                        ProductState.AVAILABLE))));
    assertEquals(new BigDecimal("10.50"), result.items().getFirst().price());
    assertEquals(ProductState.AVAILABLE, result.items().getFirst().state());
  }

  @Test
  void orderListsKeepDatesAndNestedLines() {
    var line = new OrderLine("l", "p", "Clavier", 2, BigDecimal.TEN, BigDecimal.ZERO);
    var order =
        new OrderView(
            "o",
            "c",
            "Ahmed",
            Instant.parse("2026-11-30T15:00:00Z"),
            LocalDate.of(2026, 12, 2),
            "Casa",
            OrderStatus.CREATED,
            List.of(line),
            new BigDecimal("20.00"));
    var result = roundTrip(new Orders(List.of(order))).items().getFirst();
    assertEquals(order.createdAt(), result.createdAt());
    assertEquals(order.deliveryDate(), result.deliveryDate());
    assertEquals("Clavier", result.lines().getFirst().productName());
  }
}
