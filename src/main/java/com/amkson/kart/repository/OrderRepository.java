package com.amkson.kart.repository;

import com.amkson.kart.domain.Order;
import java.util.UUID;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface OrderRepository extends R2dbcRepository<Order, UUID> {

}
