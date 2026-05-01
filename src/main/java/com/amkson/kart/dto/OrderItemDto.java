package com.amkson.kart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for OrderItem entities.
 * Represents an item within an order with quantity information.
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDto {

  /**
   * Unique identifier of the order item.
   */
  private UUID id;

  /**
   * ID of the order this item belongs to.
   */
  private UUID orderId;

  /**
   * ID of the item being ordered.
   * Must not be null.
   */
  @NotNull(message = "Item ID is required")
  private UUID itemId;

  /**
   * Quantity of the item in this order.
   * Must be greater than 0.
   */
  @Min(value = 1, message = "Quantity must be greater than 0")
  private Integer quantity;
}
