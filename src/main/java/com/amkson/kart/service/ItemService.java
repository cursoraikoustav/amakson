package com.amkson.kart.service;

import com.amkson.kart.dto.ItemDto;
import java.util.UUID;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service interface for managing items.
 * Provides reactive CRUD operations for item management.
 * All operations return reactive types for non-blocking execution.
 */
public interface ItemService {

  /**
   * Retrieves all items from the system.
   *
   * @return Flux of ItemDto containing all items
   */
  Flux<ItemDto> getAll();

  /**
   * Retrieves an item by its unique identifier.
   *
   * @param id the UUID of the item to retrieve
   * @return Mono of ItemDto if found, empty Mono otherwise
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if item is not found
   */
  Mono<ItemDto> getById(UUID id);

  /**
   * Creates a new item in the system.
   *
   * @param itemDto the item data to create
   * @return Mono of created ItemDto with generated ID
   * @throws ValidationException if validation fails
   * @throws BadRequestException if item data is invalid
   */
  Mono<ItemDto> create(ItemDto itemDto);

  /**
   * Updates an existing item.
   *
   * @param id the UUID of the item to update
   * @param itemDto the updated item data
   * @return Mono of updated ItemDto
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if item is not found
   * @throws ValidationException if validation fails
   */
  Mono<ItemDto> update(UUID id, ItemDto itemDto);

  /**
   * Deletes an item by its unique identifier.
   *
   * @param id the UUID of the item to delete
   * @return Mono<Void> indicating completion
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if item is not found
   */
  Mono<Void> delete(UUID id);

  /**
   * Generates sample items for testing purposes.
   * Creates a predefined number of sample items in the database.
   *
   * @return Mono of Boolean indicating success
   */
  Mono<Boolean> generate();
}
