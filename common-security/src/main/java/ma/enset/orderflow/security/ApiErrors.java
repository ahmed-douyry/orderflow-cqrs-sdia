package ma.enset.orderflow.security;

import java.util.NoSuchElementException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class ApiErrors {
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ProblemDetail> error(Exception exception) {
    Throwable cause = exception;
    while (cause.getCause() != null && cause.getCause() != cause) cause = cause.getCause();
    String remote =
        cause instanceof org.axonframework.messaging.RemoteHandlingException r
            ? r.getExceptionDescriptions().stream()
                .filter(
                    d ->
                        d.startsWith("java.lang.IllegalArgumentException:")
                            || d.startsWith("java.util.NoSuchElementException:"))
                .findFirst()
                .orElse("")
            : "";
    HttpStatus status =
        cause instanceof NoSuchElementException
                || remote.startsWith("java.util.NoSuchElementException:")
            ? HttpStatus.NOT_FOUND
            : cause instanceof IllegalArgumentException
                    || remote.startsWith("java.lang.IllegalArgumentException:")
                    || exception instanceof MethodArgumentNotValidException
                ? HttpStatus.BAD_REQUEST
                : cause instanceof org.springframework.security.access.AccessDeniedException
                    ? HttpStatus.FORBIDDEN
                    : HttpStatus.SERVICE_UNAVAILABLE;
    String detail =
        !remote.isEmpty()
            ? remote.substring(remote.indexOf(':') + 1).trim()
            : status == HttpStatus.SERVICE_UNAVAILABLE
                ? "Service temporairement indisponible. Réessayez dans quelques instants."
                : cause.getMessage();
    return ResponseEntity.status(status)
        .body(
            ProblemDetail.forStatusAndDetail(
                status, detail == null ? status.getReasonPhrase() : detail));
  }
}
