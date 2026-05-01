package com.amkson.kart.exception;

/**
 * Exception thrown when a requested resource is not found.
 * This exception is typically thrown when attempting to retrieve, update, or delete
 * a resource that does not exist in the database.
 */
public class ResourceNotFoundException extends BaseException {

  /**
   * Constructs a new ResourceNotFoundException with the specified detail message.
   *
   * @param message the detail message
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }

  /**
   * Constructs a new ResourceNotFoundException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  public ResourceNotFoundException(String message, Throwable cause) {
    super(message, cause);
  }
}
