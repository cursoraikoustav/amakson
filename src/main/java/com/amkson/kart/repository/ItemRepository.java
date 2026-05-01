package com.amkson.kart.repository;

import com.amkson.kart.domain.Item;
import java.util.UUID;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface ItemRepository extends R2dbcRepository<Item, UUID> {

}
