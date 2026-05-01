package com.amkson.kart.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Transfer Object for Order entities.
 * Represents an order with its associated order items.
 */
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDto {

  /**
   * Unique identifier of the order.
   */
  private UUID id;

  /**
   * Checkout status of the order.
   */
  private boolean checkout;

  /**
   * List of order items associated with this order.
   * Must contain at least one item.
   */
  @NotEmpty(message = "Order must contain at least one item")
  private List<OrderItemDto> orderItemDtos;
}
