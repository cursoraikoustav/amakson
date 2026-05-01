package com.amkson.kart.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for Item entities.
 * Represents an item that can be ordered in the kart system.
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemDto {

  /**
   * Unique identifier of the item.
   */
  private UUID id;

  /**
   * Title/name of the item.
   * Must not be blank and cannot exceed 255 characters.
   */
  @NotBlank(message = "Item title is required")
  @Size(max = 255, message = "Title cannot exceed 255 characters")
  private String title;

  /**
   * Description of the item.
   * Must not be blank and cannot exceed 1000 characters.
   */
  @NotBlank(message = "Item description is required")
  @Size(max = 1000, message = "Description cannot exceed 1000 characters")
  private String description;

  /**
   * Price of the item as a string.
   * Must not be blank and should represent a valid numeric value.
   */
  @NotBlank(message = "Item price is required")
  private String price;
}
