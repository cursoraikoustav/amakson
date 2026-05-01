package com.amkson.kart.repository;

import com.amkson.kart.domain.User;
import java.util.UUID;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

public interface UserRepository extends R2dbcRepository<User, UUID> {

}
