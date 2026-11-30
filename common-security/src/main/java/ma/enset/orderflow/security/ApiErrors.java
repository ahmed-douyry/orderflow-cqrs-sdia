package ma.enset.orderflow.security;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.NoSuchElementException;
@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> error(Exception exception) {
        Throwable cause=exception;
        while(cause.getCause()!=null && cause.getCause()!=cause) cause=cause.getCause();
        HttpStatus status=cause instanceof NoSuchElementException ? HttpStatus.NOT_FOUND
            : cause instanceof IllegalArgumentException || exception instanceof MethodArgumentNotValidException ? HttpStatus.BAD_REQUEST
            : cause instanceof org.springframework.security.access.AccessDeniedException ? HttpStatus.FORBIDDEN
            : HttpStatus.SERVICE_UNAVAILABLE;
        String detail = status==HttpStatus.SERVICE_UNAVAILABLE ? "Service temporairement indisponible. Réessayez dans quelques instants." : cause.getMessage();
        return ResponseEntity.status(status).body(ProblemDetail.forStatusAndDetail(status,detail==null ? status.getReasonPhrase() : detail));
    }
}
