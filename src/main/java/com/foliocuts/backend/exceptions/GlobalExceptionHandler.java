package com.foliocuts.backend.exceptions;

import com.foliocuts.backend.common.response.BaseResponse;
import com.foliocuts.backend.common.response.ResponseBuilder;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<BaseResponse<Map<String, String>>> handleValidationExceptions(
			MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		Map<String, String> errors = new HashMap<>();
		ex.getBindingResult().getAllErrors().forEach((error) -> {
			String fieldName = ((FieldError) error).getField();
			String errorMessage = error.getDefaultMessage();
			errors.put(fieldName, errorMessage);
		});
		log.error("Validation failed at endpoint: {} - Errors: {}", request.getRequestURI(), errors);
		return ResponseBuilder.validationError("Validation failed", errors);
	}
	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<BaseResponse<Void>>  handleConflictException(ConflictException ex, HttpServletRequest request) {
		log.error("Conflict at endpoint: {} - Message {}",request.getRequestURI(), ex.getMessage());
		return buildErrorResponse(HttpStatus.CONFLICT,ex.getMessage());
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<BaseResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex,HttpServletRequest request) {
		log.error("Not found at endpoint :{} -Message: {}", request.getRequestURI(),ex.getMessage() );
		return buildErrorResponse(HttpStatus.NOT_FOUND,ex.getMessage());
	}

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<BaseResponse<Void>> handleBadRequestException(BadRequestException ex, HttpServletRequest request) {
		log.error("Bad request at endpoint : {} Message {} ",request.getRequestURI(),ex.getMessage());
		return buildErrorResponse(HttpStatus.BAD_REQUEST,ex.getMessage());
	}

	private ResponseEntity<BaseResponse<Void>> buildErrorResponse(HttpStatus status, String message){
		return ResponseBuilder.error(status,message);
	}

}
