package com.amkson.kart.exception;

/**
 * Exception thrown when a request contains invalid data or violates business rules.
 * This exception is typically thrown during input validation or when business logic constraints are violated.
 */
public class BadRequestException extends BaseException {

  /**
   * Constructs a new BadRequestException with the specified detail message.
   *
   * @param message the detail message
   */
  public BadRequestException(String message) {
    super(message);
  }

  /**
   * Constructs a new BadRequestException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  public BadRequestException(String message, Throwable cause) {
    super(message, cause);
  }
}
