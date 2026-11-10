package in.thebuddies.api.config;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

/**
 * Problem-style errors (no stack traces to clients).
 *
 * @author code.papu
 */
@RestControllerAdvice
public class RestExceptionHandler {

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<Map<String, Object>> handleStatus(ResponseStatusException ex) {
		HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
		return ResponseEntity.status(status).body(Map.of(
			"title", status.getReasonPhrase(),
			"detail", ex.getReason() == null ? status.getReasonPhrase() : ex.getReason(),
			"status", status.value()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
		String detail = ex.getBindingResult().getFieldErrors().stream()
			.findFirst()
			.map(err -> err.getField() + " " + err.getDefaultMessage())
			.orElse("Validation failed");
		return ResponseEntity.badRequest().body(Map.of(
			"title", "Bad Request",
			"detail", detail,
			"status", 400));
	}
}
