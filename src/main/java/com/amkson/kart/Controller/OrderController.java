package com.amkson.kart.Controller;

import com.amkson.kart.constants.Constants;
import com.amkson.kart.dto.OrderDto;
import com.amkson.kart.dto.OrderItemDto;
import com.amkson.kart.service.ItemService;
import com.amkson.kart.service.OrderService;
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
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for managing orders and order items.
 * Provides reactive endpoints for CRUD operations on orders with cascade operations for order items.
 * All endpoints return reactive types (Mono/Flux) for non-blocking operations.
 */
@Slf4j
@RestController
@RequestMapping(Constants.ORDERS_PATH)
public class OrderController {

  private final OrderService orderService;
  private final ItemService itemService;

  /**
   * Constructs a new OrderController with the required dependencies.
   *
   * @param orderService the order service for business logic operations
   * @param itemService the item service for retrieving available items
   */
  public OrderController(OrderService orderService, ItemService itemService) {
    this.orderService = orderService;
    this.itemService = itemService;
  }

  /**
   * Creates a new order with associated order items.
   * This operation validates the order data and creates both the order and its items atomically.
   *
   * @param orderDto the order data to create (validated)
   * @return Mono of created OrderDto with populated IDs
   * @throws ValidationException if order data is invalid
   * @throws BadRequestException if order items are invalid
   */
  @PostMapping("/create")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<OrderDto> createOrder(@Valid @RequestBody OrderDto orderDto) {
    log.debug("REST request to create order");
    return orderService.createOrder(orderDto)
        .doOnSuccess(createdOrder -> log.info("Successfully created order with id: {}", createdOrder.getId()));
  }

  /**
   * Retrieves an order by its ID along with all associated order items.
   *
   * @param id the UUID of the order to retrieve
   * @return Mono of OrderDto with populated order items if found
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if order is not found
   */
  @GetMapping("/{id}")
  public Mono<OrderDto> getOrderById(@PathVariable UUID id) {
    log.debug("REST request to get order with id: {}", id);
    return orderService.getOrderById(id)
        .doOnSuccess(order -> log.debug("Successfully returned order with id: {}", id));
  }

  /**
   * Retrieves all orders with their associated order items.
   * This operation may be expensive for large datasets as it loads all order items.
   *
   * @return Flux of OrderDto containing all orders with their items
   */
  @GetMapping("/all")
  public Flux<OrderDto> getAllOrders() {
    log.debug("REST request to get all orders");
    return orderService.getAllOrders()
        .doOnComplete(() -> log.debug("Successfully returned all orders"));
  }

  /**
   * Updates an existing order and its associated order items.
   * This operation replaces all existing order items with the new ones provided.
   *
   * @param id the UUID of the order to update
   * @param orderDto the updated order data (validated)
   * @return Mono of updated OrderDto
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if order is not found
   * @throws ValidationException if order data is invalid
   */
  @PutMapping("/{id}")
  public Mono<OrderDto> updateOrder(@PathVariable UUID id, @Valid @RequestBody OrderDto orderDto) {
    log.debug("REST request to update order with id: {}", id);
    return orderService.updateOrder(id, orderDto)
        .doOnSuccess(updatedOrder -> log.info("Successfully updated order with id: {}", id));
  }

  /**
   * Deletes an order and all its associated order items.
   * This operation performs cascade deletion to maintain data integrity.
   *
   * @param id the UUID of the order to delete
   * @return Mono<Void> indicating completion of deletion
   * @throws IllegalArgumentException if id is null or invalid
   * @throws ResourceNotFoundException if order is not found
   */
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public Mono<Void> deleteOrder(@PathVariable UUID id) {
    log.debug("REST request to delete order with id: {}", id);
    return orderService.deleteOrder(id)
        .doOnSuccess(unused -> log.info("Successfully deleted order with id: {}", id));
  }

  /**
   * Creates a sample order using the first available item.
   * This endpoint is useful for testing and demonstration purposes.
   * It automatically creates an order with one item if items are available.
   *
   * @return Mono of created OrderDto
   * @throws RuntimeException if no items are available to create an order
   */
  @PostMapping("/create-sample")
  @ResponseStatus(HttpStatus.CREATED)
  public Mono<OrderDto> createSampleOrder() {
    log.info("REST request to create sample order");

    return itemService.getAll()
        .collectList()
        .flatMap(items -> {
          if (items.isEmpty()) {
            log.error("No items available to create sample order");
            return Mono.error(new RuntimeException(Constants.NO_ITEMS_AVAILABLE));
          }

          OrderItemDto orderItemDto = OrderItemDto.builder()
              .itemId(items.get(0).getId())
              .quantity(Constants.DEFAULT_QUANTITY)
              .build();

          OrderDto orderDto = OrderDto.builder()
              .checkout(Constants.DEFAULT_CHECKOUT_STATUS)
              .orderItemDtos(List.of(orderItemDto))
              .build();

          return orderService.createOrder(orderDto);
        })
        .doOnSuccess(createdOrder -> log.info("Successfully created sample order with id: {}", createdOrder.getId()));
  }
}
