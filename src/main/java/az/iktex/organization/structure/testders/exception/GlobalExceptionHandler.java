package az.iktex.organization.structure.testders.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String CONCURRENCY_MESSAGE =
            "Məlumat eyni anda başqa sorğu tərəfindən dəyişdirildi, yenidən cəhd edin";

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleConflict(IllegalStateException e) {
        return build(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException e) {
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraint(DataIntegrityViolationException e) {
        return build(HttpStatus.CONFLICT, "Məlumat bazadakı məhdudiyyətə uyğun deyil");
    }

    @ExceptionHandler(IllegalTransactionStateException.class)
    public ResponseEntity<ErrorResponse> handleNoTransaction(IllegalTransactionStateException e) {
        return build(HttpStatus.CONFLICT, "Bu əməliyyat yalnız mövcud tranzaksiya daxilində çağırıla bilər: " + e.getMessage());
    }

    @ExceptionHandler(ConcurrencyFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyFailureException e) {
        return build(HttpStatus.CONFLICT, CONCURRENCY_MESSAGE);
    }

    // COMMIT zamanı gələn serialization xətası
    @ExceptionHandler({JpaSystemException.class, TransactionSystemException.class})
    public ResponseEntity<ErrorResponse> handleCommitFailure(RuntimeException e) {
        if (SerializationFailure.matches(e)) {
            return build(HttpStatus.CONFLICT, CONCURRENCY_MESSAGE);
        }
        throw e;
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), message));
    }
}
