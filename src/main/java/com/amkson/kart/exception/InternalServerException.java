package com.amkson.kart.exception;

/**
 * Exception thrown when an internal server error occurs.
 * This exception is typically thrown when unexpected errors occur during processing
 * that are not caused by client input but by server-side issues.
 */
public class InternalServerException extends BaseException {

  /**
   * Constructs a new InternalServerException with the specified detail message.
   *
   * @param message the detail message
   */
  public InternalServerException(String message) {
    super(message);
  }

  /**
   * Constructs a new InternalServerException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  public InternalServerException(String message, Throwable cause) {
    super(message, cause);
  }
}
