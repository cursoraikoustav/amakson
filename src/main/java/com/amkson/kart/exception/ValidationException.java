package com.amkson.kart.exception;

/**
 * Exception thrown when a validation error occurs.
 * This exception is typically thrown when input data fails validation constraints.
 */
public class ValidationException extends BaseException {

  /**
   * Constructs a new ValidationException with the specified detail message.
   *
   * @param message the detail message
   */
  public ValidationException(String message) {
    super(message);
  }

  /**
   * Constructs a new ValidationException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  public ValidationException(String message, Throwable cause) {
    super(message, cause);
  }
}
