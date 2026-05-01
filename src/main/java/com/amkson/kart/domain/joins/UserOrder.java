package com.amkson.kart.domain.joins;

import com.amkson.kart.domain.Order;
import com.amkson.kart.domain.User;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table("kart_user_order")
public class UserOrder {

  private User user;
  private List<Order> orders;

}
