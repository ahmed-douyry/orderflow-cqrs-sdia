package ma.enset.orderflow.customer.command.controllers;

import static ma.enset.orderflow.api.Rules.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;
import ma.enset.orderflow.api.Domain.*;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commands/customers")
public class CustomerCommandController {
  private final CommandGateway commands;

  public CustomerCommandController(CommandGateway commands) {
    this.commands = commands;
  }

  public record CustomerRequest(
      @NotBlank @Size(max = 200) String name,
      @NotBlank @Size(max = 500) String address,
      @NotBlank @Email @Size(max = 254) String email,
      @NotBlank @Size(max = 50) String phone) {}

  @PostMapping
  @ResponseStatus(org.springframework.http.HttpStatus.ACCEPTED)
  public Accepted create(@Valid @RequestBody CustomerRequest r) {
    String id = UUID.randomUUID().toString();
    commands.sendAndWait(new CreateCustomer(id, r.name(), r.address(), r.email(), r.phone()));
    return new Accepted(id);
  }

  @PutMapping("/{id}")
  public Accepted update(@PathVariable String id, @Valid @RequestBody CustomerRequest r) {
    commands.sendAndWait(new UpdateCustomer(id, r.name(), r.address(), r.email(), r.phone()));
    return new Accepted(id);
  }
}
