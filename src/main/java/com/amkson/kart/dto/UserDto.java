package com.amkson.kart.dto;

import com.amkson.kart.domain.joins.UserOrder;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
  private UUID id;
  private String username;
  private String password;
  private String email;
  private Boolean isActive;

  //UserOrders
  private List<UserOrder> userOrders;
}
