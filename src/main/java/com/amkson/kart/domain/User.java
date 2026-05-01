package com.amkson.kart.domain;

import com.amkson.kart.domain.base.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table("kart_user")
public class User extends BaseEntity {
  private String username;
  private String password;
  private String email;
  private Boolean isActive;
}
