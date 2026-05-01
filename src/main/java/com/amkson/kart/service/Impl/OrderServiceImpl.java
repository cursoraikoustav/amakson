package com.amkson.kart.service.Impl;

import com.amkson.kart.constants.Constants;
import com.amkson.kart.domain.Order;
import com.amkson.kart.domain.joins.OrderItem;
import com.amkson.kart.dto.OrderDto;
import com.amkson.kart.dto.OrderItemDto;
import com.amkson.kart.exception.BadRequestException;
import com.amkson.kart.exception.ResourceNotFoundException;
import com.amkson.kart.exception.ValidationException;
import com.amkson.kart.repository.OrderItemsRepository;
import com.amkson.kart.repository.OrderRepository;
import com.amkson.kart.service.OrderService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Implementation of the OrderService interface.
 * Provides CRUD operations for managing orders and their associated order items.
 * All operations are reactive and use proper error handling with cascade operations.
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

  private final OrderRepository orderRepository;
  private final OrderItemsRepository orderItemsRepository;

  /**
   * Constructs a new OrderServiceImpl with the required dependencies.
   *
   * @param orderRepository the order repository for database operations
   * @param orderItemsRepository the order items repository for database operations
   */
  public OrderServiceImpl(OrderRepository orderRepository, OrderItemsRepository orderItemsRepository) {
    this.orderRepository = orderRepository;
    this.orderItemsRepository = orderItemsRepository;
  }

  /**
   * Creates a new order with associated order items.
   * This operation is transactional - if any part fails, the entire operation is rolled back.
   *
   * @param orderDto the order data to create
   * @return Mono of created OrderDto with populated IDs
   * @throws ValidationException if order data is invalid
   * @throws BadRequestException if order items are invalid
   */
  @Override
  @Transactional // Ensures order + items succeed or fail together
  public Mono<OrderDto> createOrder(OrderDto orderDto) {
    log.debug("Starting order creation");
    validateOrderDto(orderDto);

    Order order = new Order();
    order.setCheckout(orderDto.isCheckout());

    return orderRepository.save(order)
        .flatMap(savedOrder -> {
          // Handle case with no items
          if (CollectionUtils.isEmpty(orderDto.getOrderItemDtos())) {
            return Mono.just(mapToDto(savedOrder, List.of()));
          }

          // Save items and transform back to DTOs to capture IDs
          return Flux.fromIterable(orderDto.getOrderItemDtos())
              .concatMap(itemDto -> {
                validateOrderItemDto(itemDto);

                OrderItem item = new OrderItem();
                item.setOrderId(savedOrder.getId());
                item.setItemId(itemDto.getItemId());
                item.setQuantity(itemDto.getQuantity());

                return orderItemsRepository.save(item)
                    .map(this::mapToItemDto); // Captures the generated ID
              })
              .collectList() // Aggregates the Flux<OrderItemDto> into Mono<List<OrderItemDto>>
              .map(savedItems -> mapToDto(savedOrder, savedItems));
        })
        .doOnSuccess(dto -> log.info("Successfully created order with id: {}", dto.getId()))
        .doOnError(e -> log.error("Failed to create order", e));
  }

  /**
   * Retrieves an order by its ID along with all associated order items.
   *
   * @param id the UUID of the order to retrieve
   * @return Mono of OrderDto with populated order items if found
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if order is not found
   */
  @Override
  public Mono<OrderDto> getOrderById(UUID id) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ORDER_ID_REQUIRED);
    }

    log.debug("Retrieving order with id: {}", id);
    return orderRepository.findById(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ORDER_NOT_FOUND + id)))
        .flatMap(order -> orderItemsRepository.findAll()
            .filter(orderItem -> orderItem.getOrderId().equals(id))
            .map(this::mapToOrderItemDto)
            .collectList()
            .map(orderItems -> OrderDto.builder()
                .id(order.getId())
                .checkout(order.isCheckout())
                .orderItemDtos(orderItems)
                .build()))
        .doOnSuccess(order -> log.debug("Successfully retrieved order with id: {}", id));
  }

  /**
   * Retrieves all orders with their associated order items.
   * This operation may be expensive for large datasets.
   *
   * @return Flux of OrderDto containing all orders with their items
   */
  @Override
  public Flux<OrderDto> getAllOrders() {
    log.debug("Retrieving all orders");
    return orderRepository.findAll()
        .flatMap(order -> orderItemsRepository.findAll()
            .filter(orderItem -> orderItem.getOrderId().equals(order.getId()))
            .map(this::mapToOrderItemDto)
            .collectList()
            .map(orderItems -> OrderDto.builder()
                .id(order.getId())
                .checkout(order.isCheckout())
                .orderItemDtos(orderItems)
                .build()))
        .doOnComplete(() -> log.debug("Successfully retrieved all orders"));
  }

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
  @Override
  public Mono<OrderDto> updateOrder(UUID id, OrderDto orderDto) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ORDER_ID_REQUIRED);
    }

    log.debug(Constants.LOG_ORDER_UPDATE, id);
    validateOrderDto(orderDto);

    return orderRepository.findById(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ORDER_NOT_FOUND + id)))
        .flatMap(existingOrder -> {
          existingOrder.setCheckout(orderDto.isCheckout());
          return orderRepository.save(existingOrder);
        })
        .flatMap(savedOrder -> {
          // Delete existing order items
          return orderItemsRepository.findAll()
              .filter(orderItem -> orderItem.getOrderId().equals(id))
              .flatMap(orderItemsRepository::delete)
              .then(Mono.just(savedOrder));
        })
        .flatMap(savedOrder -> {
          // Save new order items
          if (!CollectionUtils.isEmpty(orderDto.getOrderItemDtos())) {
            return Flux.fromIterable(orderDto.getOrderItemDtos())
                .flatMap(orderItemDto -> {
                  validateOrderItemDto(orderItemDto);
                  OrderItem orderItem = new OrderItem();
                  orderItem.setOrderId(savedOrder.getId());
                  orderItem.setItemId(orderItemDto.getItemId());
                  orderItem.setQuantity(orderItemDto.getQuantity());
                  return orderItemsRepository.save(orderItem);
                })
                .then(Mono.just(savedOrder));
          }
          return Mono.just(savedOrder);
        })
        .map(savedOrder -> OrderDto.builder()
            .id(savedOrder.getId())
            .checkout(savedOrder.isCheckout())
            .orderItemDtos(orderDto.getOrderItemDtos())
            .build())
        .doOnSuccess(updatedOrder -> log.info("Successfully updated order with id: {}", id));
  }

  /**
   * Deletes an order and all its associated order items.
   * This operation performs cascade deletion.
   *
   * @param id the UUID of the order to delete
   * @return Mono<Void> indicating completion
   * @throws IllegalArgumentException if id is null
   * @throws ResourceNotFoundException if order is not found
   */
  @Override
  public Mono<Void> deleteOrder(UUID id) {
    if (id == null) {
      throw new IllegalArgumentException(Constants.ORDER_ID_REQUIRED);
    }

    log.debug(Constants.LOG_ORDER_DELETION, id);
    return orderRepository.findById(id)
        .switchIfEmpty(Mono.error(new ResourceNotFoundException(
            Constants.ORDER_NOT_FOUND + id)))
        .flatMap(order -> orderItemsRepository.findAll()
            .filter(orderItem -> orderItem.getOrderId().equals(id))
            .flatMap(orderItemsRepository::delete)
            .then(orderRepository.deleteById(id)))
        .doOnSuccess(unused -> log.info("Successfully deleted order with id: {}", id));
  }

  /**
   * Validates OrderDto for required fields and constraints.
   *
   * @param orderDto the order DTO to validate
   * @throws ValidationException if validation fails
   */
  private void validateOrderDto(OrderDto orderDto) {
    if (orderDto == null) {
      throw new ValidationException("Order data is required");
    }

    if (CollectionUtils.isEmpty(orderDto.getOrderItemDtos())) {
      throw new ValidationException(Constants.ORDER_ITEMS_REQUIRED);
    }
  }

  /**
   * Validates OrderItemDto for required fields and constraints.
   *
   * @param orderItemDto the order item DTO to validate
   * @throws ValidationException if validation fails
   */
  private void validateOrderItemDto(OrderItemDto orderItemDto) {
    if (orderItemDto == null) {
      throw new ValidationException("Order item data is required");
    }

    if (orderItemDto.getItemId() == null) {
      throw new ValidationException(Constants.INVALID_ITEM_ID);
    }

    if (orderItemDto.getQuantity() == null || orderItemDto.getQuantity() <= 0) {
      throw new ValidationException(Constants.INVALID_QUANTITY);
    }
  }

  /**
   * Maps an OrderItem entity to OrderItemDto.
   *
   * @param orderItem the order item entity
   * @return OrderItemDto representation
   */
  private OrderItemDto mapToOrderItemDto(OrderItem orderItem) {
    return OrderItemDto.builder()
        .id(orderItem.getId())
        .orderId(orderItem.getOrderId())
        .itemId(orderItem.getItemId())
        .quantity(orderItem.getQuantity())
        .build();
  }

  private OrderDto mapToDto(Order order, List<OrderItemDto> items) {
    return OrderDto.builder()
        .id(order.getId())
        .checkout(order.isCheckout())
        .orderItemDtos(items)
        .build();
  }

  private OrderItemDto mapToItemDto(OrderItem item) {
    return OrderItemDto.builder()
        .id(item.getId()) // ID is now populated from save()
        .itemId(item.getItemId())
        .quantity(item.getQuantity())
        .build();
  }
}
