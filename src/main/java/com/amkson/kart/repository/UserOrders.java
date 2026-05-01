package com.amkson.kart.repository;

import java.util.UUID;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface UserOrders extends R2dbcRepository<UserOrders, UUID> {

}
