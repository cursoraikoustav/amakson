package com.amkson.kart.domain.joins;

import com.amkson.kart.domain.Item;
import com.amkson.kart.domain.Order;
import com.amkson.kart.domain.base.BaseEntity;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table("kart_order_item")
public class OrderItem extends BaseEntity {
  private UUID orderId;
  private UUID itemId;
  private Integer quantity;
}
