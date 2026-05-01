package com.amkson.kart.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for error responses.
 * Provides a standardized format for API error responses.
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponseDto {

  /**
   * HTTP status code.
   */
  private int status;

  /**
   * Error message describing what went wrong.
   */
  private String message;

  /**
   * Detailed error description (optional).
   */
  private String details;

  /**
   * Path of the request that caused the error.
   */
  private String path;

  /**
   * Timestamp when the error occurred.
   */
  @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
  private LocalDateTime timestamp;
}
