package com.amkson.kart.utill;

import com.amkson.kart.domain.Item;
import com.amkson.kart.enums.GenerationType;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.data.r2dbc.mapping.event.BeforeConvertCallback;
import org.springframework.data.relational.core.sql.SqlIdentifier;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;
import reactor.core.publisher.Mono;

@Component
public class InsertIdCallBack implements BeforeConvertCallback<Object> {

  @Override
  public @NonNull Mono<Object> onBeforeConvert(@NonNull Object entity, @NonNull SqlIdentifier table) {
    ReflectionUtils.doWithFields(entity.getClass(), field -> {
      if (field.isAnnotationPresent(GeneratedValue.class)) {
        ReflectionUtils.makeAccessible(field);

        if (ReflectionUtils.getField(field, entity) == null) {
          GeneratedValue g = field.getAnnotation(GeneratedValue.class);
          GenerationType generationType = g!=null?g.generationType():GenerationType.DEFAULT;
          Object generated = generateId(generationType);

          ReflectionUtils.setField(field, entity, generated);
        }
      }
    });
    return Mono.just(entity);
  }

  private Object generateId(GenerationType generationType) {
    return switch (generationType) {
      case GenerationType.DEFAULT -> UUID.randomUUID();
      case GenerationType.UUID -> UUID.randomUUID();
    };
  }

}
