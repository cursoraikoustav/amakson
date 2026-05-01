package com.amkson.kart.domain;

import com.amkson.kart.domain.base.BaseEntity;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table("kart_item")
public class Item extends BaseEntity {
  private String title;
  private String description;
  private String price;
}
