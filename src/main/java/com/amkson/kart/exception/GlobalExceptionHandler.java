package com.amkson.kart.exception;

import com.amkson.kart.dto.ErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;

/**
 * Global exception handler for the Kart application.
 * Provides centralized exception handling for both MVC and WebFlux controllers.
 * Converts exceptions to standardized error responses.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles ResourceNotFoundException.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(
      ResourceNotFoundException ex, HttpServletRequest request) {

    log.warn("Resource not found: {}", ex.getMessage());

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.NOT_FOUND.value())
        .message(ex.getMessage())
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }

  /**
   * Handles BadRequestException.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<ErrorResponseDto> handleBadRequestException(
      BadRequestException ex, HttpServletRequest request) {

    log.warn("Bad request: {}", ex.getMessage());

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .message(ex.getMessage())
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles ValidationException.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<ErrorResponseDto> handleValidationException(
      ValidationException ex, HttpServletRequest request) {

    log.warn("Validation error: {}", ex.getMessage());

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .message(ex.getMessage())
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles WebExchangeBindException for validation errors.
   *
   * @param ex the exception
   * @param exchange the server web exchange (for WebFlux)
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(WebExchangeBindException.class)
  public ResponseEntity<ErrorResponseDto> handleWebExchangeBindException(
      WebExchangeBindException ex, ServerWebExchange exchange) {

    log.warn("Binding error: {}", ex.getMessage());

    String errorMessage = ex.getFieldErrors().stream()
        .map(error -> error.getField() + ": " + error.getDefaultMessage())
        .reduce((a, b) -> a + "; " + b)
        .orElse("Validation failed");

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .message("Validation failed")
        .details(errorMessage)
        .path(exchange.getRequest().getPath().value())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles InternalServerException.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(InternalServerException.class)
  public ResponseEntity<ErrorResponseDto> handleInternalServerException(
      InternalServerException ex, HttpServletRequest request) {

    log.error("Internal server error: {}", ex.getMessage(), ex);

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
        .message("An internal server error occurred")
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }

  /**
   * Handles IllegalArgumentException.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponseDto> handleIllegalArgumentException(
      IllegalArgumentException ex, HttpServletRequest request) {

    log.warn("Illegal argument: {}", ex.getMessage());

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.BAD_REQUEST.value())
        .message(ex.getMessage())
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles all other exceptions.
   *
   * @param ex the exception
   * @param request the HTTP servlet request
   * @return ResponseEntity with error details
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponseDto> handleGenericException(
      Exception ex, HttpServletRequest request) {

    log.error("Unexpected error: {}", ex.getMessage(), ex);

    ErrorResponseDto errorResponse = ErrorResponseDto.builder()
        .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
        .message("An unexpected error occurred")
        .path(request.getRequestURI())
        .timestamp(LocalDateTime.now())
        .build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
  }
}
