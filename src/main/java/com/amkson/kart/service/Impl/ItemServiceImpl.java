package com.amkson.kart.service.Impl;

import com.amkson.kart.constants.Constants;
import com.amkson.kart.domain.Item;
import com.amkson.kart.dto.ItemDto;
import com.amkson.kart.exception.BadRequestException;
import com.amkson.kart.exception.ResourceNotFoundException;
import com.amkson.kart.exception.ValidationException;
import com.amkson.kart.repository.ItemRepository;
import com.amkson.kart.service.ItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Implementation of the ItemService interface.
 * Provides CRUD operations for managing items in the kart system.
 * All operations are reactive and use proper error handling.
 */
@Slf4j
@Service
public class ItemServiceImpl implements ItemService {

  private final ItemRepository itemRepository;

  /**
   * Constructs a new ItemServiceImpl with the required dependencies.
   *
   * @param itemRepository the item repository for database operations
   */
  public ItemServiceImpl(ItemRepository itemRepository) {
    this.itemRepository = itemRepository;
  }

  /**
   * Retrieves all items from the database.
   *
   * @return Flux of ItemDto containing all items
   */
  @Override
  public Flux<ItemDto> getAll() {
    log.debug("Retrieving all items");
    return itemRepository.findAll()
        .map(this::mapToDto)
        .doOnComplete(() -> log.debug("Successfully retrieved all items"));
  }

  /**
   * Retrieves an item by its ID.
   *
   * @param id the UUID of the item to retrieve
   * @return Mono of ItemDto if found, empty Mono otherwise
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if item is not found
   */
  @Override
  public Mono<ItemDto> getById(UUID id) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ITEM_ID_REQUIRED);
    }

    log.debug(Constants.LOG_ITEM_UPDATE, id);
    return itemRepository.findById(id)
        .map(this::mapToDto)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ITEM_NOT_FOUND + id)))
        .doOnSuccess(item -> log.debug("Successfully retrieved item with id: {}", id));
  }

  /**
   * Creates a new item.
   *
   * @param itemDto the item data to create
   * @return Mono of created ItemDto
   * @throws ValidationException if validation fails
   * @throws BadRequestException if item data is invalid
   */
  @Override
  public Mono<ItemDto> create(ItemDto itemDto) {
    log.debug(Constants.LOG_ITEM_CREATION, itemDto.getTitle());

    validateItemDto(itemDto);

    Item item = new Item();
    item.setTitle(itemDto.getTitle());
    item.setDescription(itemDto.getDescription());
    item.setPrice(itemDto.getPrice());

    return itemRepository.save(item)
        .map(this::mapToDto)
        .doOnSuccess(savedItem -> log.info("Successfully created item with id: {}", savedItem.getId()));
  }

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
  @Override
  public Mono<ItemDto> update(UUID id, ItemDto itemDto) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ITEM_ID_REQUIRED);
    }

    log.debug(Constants.LOG_ITEM_UPDATE, id);
    validateItemDto(itemDto);

    return itemRepository.findById(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ITEM_NOT_FOUND + id)))
        .flatMap(existingItem -> {
          existingItem.setTitle(itemDto.getTitle());
          existingItem.setDescription(itemDto.getDescription());
          existingItem.setPrice(itemDto.getPrice());
          return itemRepository.save(existingItem);
        })
        .map(this::mapToDto)
        .doOnSuccess(updatedItem -> log.info("Successfully updated item with id: {}", id));
  }

  /**
   * Deletes an item by its ID.
   *
   * @param id the UUID of the item to delete
   * @return Mono<Void> indicating completion
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if item is not found
   */
  @Override
  public Mono<Void> delete(UUID id) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ITEM_ID_REQUIRED);
    }

    log.debug(Constants.LOG_ITEM_DELETION, id);
    return itemRepository.findById(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ITEM_NOT_FOUND + id)))
        .flatMap(item -> itemRepository.deleteById(id))
        .doOnSuccess(unused -> log.info("Successfully deleted item with id: {}", id));
  }

  /**
   * Generates sample items for testing purposes.
   *
   * @return Mono<Boolean> indicating success
   */
  @Override
  public Mono<Boolean> generate() {
    log.info(Constants.LOG_SAMPLE_DATA_GENERATION, Constants.SAMPLE_ITEMS_COUNT);

    return Flux.range(0, Constants.SAMPLE_ITEMS_COUNT)
        .flatMap(i -> {
          Item item = new Item();
          item.setDescription(Constants.SAMPLE_ITEM_DESCRIPTION_PREFIX + i);
          item.setPrice(Integer.toString(i));
          item.setTitle(Constants.SAMPLE_ITEM_TITLE_PREFIX + i);
          return itemRepository.save(item);
        })
        .then(Mono.just(Boolean.TRUE))
        .doOnSuccess(unused -> log.info(Constants.ITEMS_GENERATED_SUCCESSFULLY));
  }

  /**
   * Validates ItemDto for required fields and constraints.
   *
   * @param itemDto the item DTO to validate
   * @throws ValidationException if validation fails
   */
  private void validateItemDto(ItemDto itemDto) {
    if (itemDto == null) {
      throw new ValidationException("Item data is required");
    }

    if (!StringUtils.hasText(itemDto.getTitle())) {
      throw new ValidationException(Constants.TITLE_REQUIRED);
    }

    if (!StringUtils.hasText(itemDto.getDescription())) {
      throw new ValidationException(Constants.DESCRIPTION_REQUIRED);
    }

    if (!StringUtils.hasText(itemDto.getPrice())) {
      throw new ValidationException(Constants.PRICE_REQUIRED);
    }

    if (itemDto.getTitle().length() > 255) {
      throw new ValidationException(Constants.TITLE_TOO_LONG);
    }

    if (itemDto.getDescription().length() > 1000) {
      throw new ValidationException(Constants.DESCRIPTION_TOO_LONG);
    }

    // Validate price format (should be numeric)
    try {
      Double.parseDouble(itemDto.getPrice());
    } catch (NumberFormatException e) {
      throw new ValidationException(Constants.PRICE_FORMAT_INVALID);
    }
  }

  /**
   * Maps an Item entity to ItemDto.
   *
   * @param item the item entity
   * @return ItemDto representation
   */
  private ItemDto mapToDto(Item item) {
    return ItemDto.builder()
        .id(item.getId())
        .title(item.getTitle())
        .description(item.getDescription())
        .price(item.getPrice())
        .build();
  }
}
