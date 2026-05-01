package com.amkson.kart.domain.base;

import com.amkson.kart.enums.GenerationType;
import com.amkson.kart.utill.GeneratedValue;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;

@Setter
@Getter
public class BaseEntity {

  @Id
  @GeneratedValue(generationType = GenerationType.UUID)
  private UUID id;
}
