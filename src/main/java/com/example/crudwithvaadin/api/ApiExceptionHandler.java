package com.example.crudwithvaadin.api;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Turns the exceptions of the REST controllers into JSON answers with the
 * expected HTTP status code. Limited to the API package so that the Vaadin user
 * interface keeps its own error handling.
 */
@RestControllerAdvice(basePackages = "com.example.crudwithvaadin.api")
public class ApiExceptionHandler {

	/** A customer that does not exist was requested: 404 Not Found. */
	@ExceptionHandler(CustomerNotFoundException.class)
	public ResponseEntity<ApiError> handleNotFound(CustomerNotFoundException exception,
			HttpServletRequest request) {
		return build(HttpStatus.NOT_FOUND, exception.getMessage(), request, null);
	}

	/** A request body that breaks a validation rule: 400 Bad Request. */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
			fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
		}
		return build(HttpStatus.BAD_REQUEST, "Validation failed", request, fieldErrors);
	}

	/** A body that is not readable JSON: 400 Bad Request. */
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiError> handleUnreadableBody(HttpMessageNotReadableException exception,
			HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Malformed JSON request body", request, null);
	}

	/** An identifier that is not a number, for example /api/customers/abc: 400 Bad Request. */
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException exception,
			HttpServletRequest request) {
		String message = "Parameter '" + exception.getName() + "' has an invalid value: "
				+ exception.getValue();
		return build(HttpStatus.BAD_REQUEST, message, request, null);
	}

	private ResponseEntity<ApiError> build(HttpStatus status, String message,
			HttpServletRequest request, Map<String, String> fieldErrors) {
		ApiError body = new ApiError(OffsetDateTime.now(), status.value(),
				status.getReasonPhrase(), message, request.getRequestURI(), fieldErrors);
		return ResponseEntity.status(status).body(body);
	}

}
