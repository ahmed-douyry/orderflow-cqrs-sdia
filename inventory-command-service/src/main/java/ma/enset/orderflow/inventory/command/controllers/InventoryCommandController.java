package ma.enset.orderflow.inventory.command.controllers;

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
@RequestMapping("/api/commands")
public class InventoryCommandController {
  private final CommandGateway commands;
  private final QueryGateway queries;

  public InventoryCommandController(CommandGateway commands, QueryGateway queries) {
    this.commands = commands;
    this.queries = queries;
  }

  public record CategoryRequest(
      @NotBlank @Size(max = 200) String name, @NotBlank @Size(max = 1000) String description) {}

  public record ProductRequest(
      @NotBlank @Size(max = 200) String name,
      @NotBlank String categoryId,
      @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal price,
      @Min(0) int stock,
      @NotNull ProductState state) {}

  public record StockRequest(int delta) {}

  public record StateRequest(@NotNull ProductState state) {}

  @PostMapping("/categories")
  @ResponseStatus(org.springframework.http.HttpStatus.ACCEPTED)
  public Accepted category(@Valid @RequestBody CategoryRequest r) {
    String id = UUID.randomUUID().toString();
    commands.sendAndWait(new CreateCategory(id, r.name(), r.description()));
    return new Accepted(id);
  }

  @PostMapping("/products")
  @ResponseStatus(org.springframework.http.HttpStatus.ACCEPTED)
  public Accepted product(@Valid @RequestBody ProductRequest r) {
    require(
        queries.query(new CategoryById(r.categoryId()), CategoryView.class).join() != null,
        "Catégorie introuvable");
    String id = UUID.randomUUID().toString();
    commands.sendAndWait(
        new CreateProduct(id, r.name(), r.categoryId(), r.price(), r.stock(), r.state()));
    return new Accepted(id);
  }

  @PatchMapping("/products/{id}/stock")
  public Accepted stock(@PathVariable String id, @RequestBody StockRequest r) {
    commands.sendAndWait(new ChangeStock(id, r.delta()));
    return new Accepted(id);
  }

  @PatchMapping("/products/{id}/state")
  public Accepted state(@PathVariable String id, @Valid @RequestBody StateRequest r) {
    commands.sendAndWait(new ChangeProductState(id, r.state()));
    return new Accepted(id);
  }
}
