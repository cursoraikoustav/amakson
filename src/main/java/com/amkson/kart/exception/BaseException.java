package com.amkson.kart.exception;

/**
 * Base exception class for all application-specific exceptions.
 * Provides a consistent way to handle errors throughout the application.
 */
public abstract class BaseException extends RuntimeException {

  /**
   * Constructs a new BaseException with the specified detail message.
   *
   * @param message the detail message
   */
  protected BaseException(String message) {
    super(message);
  }

  /**
   * Constructs a new BaseException with the specified detail message and cause.
   *
   * @param message the detail message
   * @param cause the cause of this exception
   */
  protected BaseException(String message, Throwable cause) {
    super(message, cause);
  }
}
