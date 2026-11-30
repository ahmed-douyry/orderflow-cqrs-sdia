package ma.enset.orderflow.order.command.controllers;

import static ma.enset.orderflow.api.Rules.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands/orders")
public class OrderCommandController {
  private final CommandGateway commands;
  private final QueryGateway queries;

  public OrderCommandController(CommandGateway commands, QueryGateway queries) {
    this.commands = commands;
    this.queries = queries;
  }

  public record LineRequest(
      @NotBlank String productId,
      @Min(1) int quantity,
      @NotNull @DecimalMin("0") @DecimalMax("1") BigDecimal discount) {}

  public record OrderRequest(
      @NotBlank String customerId,
      @NotNull @FutureOrPresent LocalDate deliveryDate,
      @NotBlank @Size(max = 500) String deliveryAddress,
      @NotEmpty @Size(max = 100) List<@Valid LineRequest> lines) {}

  public record StatusRequest(@NotNull OrderStatus status) {}

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.ACCEPTED)
  public Accepted create(@Valid @RequestBody OrderRequest r) {
    CustomerView customer =
        queries.query(new CustomerById(r.customerId()), CustomerView.class).join();
    require(customer != null, "Client introuvable");
    List<OrderLine> lines = new ArrayList<>();
    for (LineRequest line : r.lines()) {
      ProductView p = queries.query(new ProductById(line.productId()), ProductView.class).join();
      require(p != null, "Produit introuvable");
      require(
          p.state() == ProductState.AVAILABLE && p.stock() >= line.quantity(),
          "Produit indisponible ou stock insuffisant");
      // Le prix est toujours repris du catalogue, jamais du navigateur.
      lines.add(
          new OrderLine(
              UUID.randomUUID().toString(),
              p.id(),
              p.name(),
              line.quantity(),
              p.price(),
              line.discount()));
    }
    String id = UUID.randomUUID().toString();
    commands.sendAndWait(
        new CreateOrder(
            id,
            customer.id(),
            customer.name(),
            Instant.now(),
            r.deliveryDate(),
            r.deliveryAddress(),
            lines));
    return new Accepted(id);
  }

  @PatchMapping("/{id}/status")
  public Accepted status(@PathVariable String id, @Valid @RequestBody StatusRequest r) {
    commands.sendAndWait(new ChangeOrderStatus(id, r.status()));
    return new Accepted(id);
  }
}
