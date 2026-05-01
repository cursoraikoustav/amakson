package com.amkson.kart.Controller;

import com.amkson.kart.constants.Constants;
import com.amkson.kart.dto.ItemDto;
import com.amkson.kart.exception.ResourceNotFoundException;
import com.amkson.kart.service.ItemService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import jakarta.validation.Valid;
import java.util.UUID;

/**
 * REST Controller for managing items.
 * Provides reactive endpoints for CRUD operations on items.
 * All endpoints return reactive types (Mono/Flux) for non-blocking operations.
 */
@Slf4j
@RestController
@RequestMapping(Constants.ITEMS_PATH)
public class ItemController {

  private final ItemService itemService;

  /**
   * Constructs a new ItemController with the required dependencies.
   *
   * @param itemService the item service for business logic operations
   */
  public ItemController(ItemService itemService) {
    this.itemService = itemService;
  }

  /**
   * Retrieves all items.
   *
   * @return Flux of ItemDto containing all items in the system
   */
  @GetMapping("get")
  public Flux<ItemDto> getAllItems() {
    log.debug("REST request to get all items");
    return itemService.getAll()
        .doOnComplete(() -> log.debug("Successfully returned all items"));
  }

  /**
   * Generates sample items for testing purposes.
   * Creates a predefined number of sample items in the database.
   *
   * @return Mono of Boolean indicating success of the operation
   */
  @PostMapping("generate")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<Boolean> generateSampleItems() {
    log.info("REST request to generate sample items");
    return itemService.generate()
        .doOnSuccess(success -> log.info("Successfully generated sample items"));
  }

  /**
   * Retrieves an item by its ID.
   *
   * @param id the UUID of the item to retrieve
   * @return Mono of ItemDto if found
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if item is not found
   */
  @GetMapping("/{id}")
  public Mono<ItemDto> getItemById(@PathVariable UUID id) {
    log.debug("REST request to get item with id: {}", id);
    return itemService.getById(id)
        .doOnSuccess(item -> log.debug("Successfully returned item with id: {}", id));
  }

  /**
   * Creates a new item.
   *
   * @param itemDto the item data to create (validated)
   * @return Mono of created ItemDto with generated ID
   * @throws ValidationException if validation fails
   * @throws BadRequestException if item data is invalid
   */
  @PostMapping("create")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<ItemDto> createItem(@Valid @RequestBody ItemDto itemDto) {
    log.debug("REST request to create item: {}", itemDto.getTitle());
    return itemService.create(itemDto)
        .doOnSuccess(createdItem -> log.info("Successfully created item with id: {}", createdItem.getId()));
  }

  /**
   * Updates an existing item.
   *
   * @param id the UUID of the item to update
   * @param itemDto the updated item data (validated)
   * @return Mono of updated ItemDto
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if item is not found
   * @throws ValidationException if validation fails
   */
  @PutMapping("update/{id}")
  public Mono<ItemDto> updateItem(@PathVariable UUID id, @Valid @RequestBody ItemDto itemDto) {
    log.debug("REST request to update item with id: {}", id);
    return itemService.update(id, itemDto)
        .doOnSuccess(updatedItem -> log.info("Successfully updated item with id: {}", id));
  }

  /**
   * Deletes an item by its ID.
   *
   * @param id the UUID of the item to delete
   * @return Mono<Void> indicating completion of deletion
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if item is not found
   */
  @DeleteMapping("delete/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Mono<Void> deleteItem(@PathVariable UUID id) {
    log.debug("REST request to delete item with id: {}", id);
    return itemService.delete(id)
        .doOnSuccess(unused -> log.info("Successfully deleted item with id: {}", id));
  }
}
