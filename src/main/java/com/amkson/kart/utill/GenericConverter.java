package com.amkson.kart.utill;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.modelmapper.ModelMapper;
import reactor.core.publisher.Mono;

public class GenericConverter {
  private final ModelMapper modelMapper;
  private final ObjectMapper objectMapper;

  public GenericConverter(ModelMapper modelMapper, ObjectMapper objectMapper) {
    this.modelMapper = modelMapper;
    this.objectMapper = objectMapper;
  }

  public <T> String convertToJson(T dto) {
    try {
      return objectMapper.writeValueAsString(dto);
    } catch (Exception e) {
      throw new RuntimeException("Error converting DTO to JSON", e);
    }
  }

  public <S, T> Mono<T> convert(S source, Class<T> targetClass) {
    return (source == null) ? Mono.empty() : Mono.fromCallable(() -> modelMapper.map(source, targetClass));
  }
}
