package com.amkson.kart.service;

import com.amkson.kart.dto.OrderDto;
import com.amkson.kart.exception.ResourceNotFoundException;
import java.util.UUID;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service interface for managing orders and their associated order items.
 * Provides reactive CRUD operations for order management with cascade operations.
 * All operations return reactive types for non-blocking execution.
 */
public interface OrderService {

  /**
   * Creates a new order with associated order items.
   * This operation is transactional - both order and order items are created atomically.
   *
   * @param orderDto the order data to create
   * @return Mono of created OrderDto with populated IDs
   * @throws ValidationException if order data is invalid
   * @throws BadRequestException if order items are invalid
   */
  Mono<OrderDto> createOrder(OrderDto orderDto);

  /**
   * Retrieves an order by its unique identifier along with all associated order items.
   *
   * @param id the UUID of the order to retrieve
   * @return Mono of OrderDto with populated order items if found
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if order is not found
   */
  Mono<OrderDto> getOrderById(UUID id);

  /**
   * Retrieves all orders with their associated order items.
   * This operation may be expensive for large datasets.
   *
   * @return Flux of OrderDto containing all orders with their items
   */
  Flux<OrderDto> getAllOrders();

  /**
   * Updates an existing order and its associated order items.
   * This operation replaces all existing order items with the new ones provided.
   *
   * @param id the UUID of the order to update
   * @param orderDto the updated order data
   * @return Mono of updated OrderDto
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if order is not found
   * @throws ValidationException if order data is invalid
   */
  Mono<OrderDto> updateOrder(UUID id, OrderDto orderDto);

  /**
   * Deletes an order and all its associated order items.
   * This operation performs cascade deletion to maintain data integrity.
   *
   * @param id the UUID of the order to delete
   * @return Mono<Void> indicating completion
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if order is not found
   */
  Mono<Void> deleteOrder(UUID id);
}
