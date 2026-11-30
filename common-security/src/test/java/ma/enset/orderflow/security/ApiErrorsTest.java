package ma.enset.orderflow.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.axonframework.commandhandling.CommandExecutionException;
import org.axonframework.messaging.RemoteExceptionDescription;
import org.axonframework.messaging.RemoteHandlingException;
import org.junit.jupiter.api.Test;

class ApiErrorsTest {
  ApiErrors errors = new ApiErrors();

  @Test
  void localValidationIsBadRequest() {
    assertEquals(
        400, errors.error(new IllegalArgumentException("Email invalide")).getStatusCode().value());
  }

  @Test
  void remoteValidationKeepsItsStructuredDetails() {
    var remote =
        new RemoteHandlingException(new RemoteExceptionDescription(List.of("Stock insuffisant")));
    var details = new LinkedHashMap<>(Map.of("code", "VALIDATION", "message", "Stock insuffisant"));
    var response = errors.error(new CommandExecutionException("Commande refusée", remote, details));
    assertEquals(400, response.getStatusCode().value());
    assertEquals("Stock insuffisant", response.getBody().getDetail());
  }

  @Test
  void infrastructureFailuresRemainUnavailable() {
    var remote =
        new RemoteHandlingException(
            new RemoteExceptionDescription(List.of("Aucun handler disponible")));
    assertEquals(503, errors.error(remote).getStatusCode().value());
  }

  @Test
  void missingEntityIsNotFound() {
    assertEquals(
        404, errors.error(new NoSuchElementException("Introuvable")).getStatusCode().value());
  }
}
