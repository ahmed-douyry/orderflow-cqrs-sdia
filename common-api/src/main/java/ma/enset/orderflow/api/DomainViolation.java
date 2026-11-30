package ma.enset.orderflow.api;

import java.util.LinkedHashMap;
import java.util.Map;
import org.axonframework.commandhandling.CommandExecutionException;

/** Détails structurés conservés par Axon lorsque l'erreur traverse le bus gRPC. */
public final class DomainViolation extends CommandExecutionException {
  public DomainViolation(String message) {
    super(message, null, details(message));
  }

  private static Map<String, String> details(String message) {
    Map<String, String> result = new LinkedHashMap<>();
    result.put("code", "VALIDATION");
    result.put("message", message);
    return result;
  }
}
