package com.amkson.kart.repository;

import com.amkson.kart.domain.joins.OrderItem;
import java.util.UUID;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface OrderItemsRepository extends R2dbcRepository<OrderItem, UUID> {

}
