package ma.enset.orderflow.security;

import java.util.Map;
import java.util.NoSuchElementException;
import org.axonframework.messaging.HandlerExecutionException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiErrors {
  private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ApiErrors.class);

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetail> error(Exception exception) {
    Object details = HandlerExecutionException.resolveDetails(exception).orElse(null);
    if (details instanceof Map<?, ?> violation && "VALIDATION".equals(violation.get("code"))) {
      return problem(HttpStatus.BAD_REQUEST, String.valueOf(violation.get("message")));
    }
    Throwable cause = exception;
    while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
    HttpStatus status =
        cause instanceof NoSuchElementException
            ? HttpStatus.NOT_FOUND
            : cause instanceof IllegalArgumentException
                    || exception instanceof MethodArgumentNotValidException
                    || exception instanceof HttpMessageNotReadableException
                ? HttpStatus.BAD_REQUEST
                : cause instanceof org.springframework.security.access.AccessDeniedException
                    ? HttpStatus.FORBIDDEN
                    : HttpStatus.SERVICE_UNAVAILABLE;
    if (status == HttpStatus.SERVICE_UNAVAILABLE) {
      LOG.warn("Échec d'une requête API", exception);
      return problem(
          status, "Service temporairement indisponible. Réessayez dans quelques instants.");
    }
    return problem(status, cause.getMessage());
  }

  private ResponseEntity<ProblemDetail> problem(HttpStatus status, String detail) {
    return ResponseEntity.status(status)
        .body(
            ProblemDetail.forStatusAndDetail(
                status, detail == null ? status.getReasonPhrase() : detail));
  }
}
