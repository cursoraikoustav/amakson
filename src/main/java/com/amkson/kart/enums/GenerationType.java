package com.amkson.kart.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum GenerationType {
  DEFAULT("default"),
  UUID("uuid");

  private final String code;

  // The Map: Keyed by 'code' for O(1) lookup performance
  private static final Map<String, GenerationType> ENUM_MAP;

  static {
    ENUM_MAP = Arrays.stream(GenerationType.values())
        .collect(Collectors.toUnmodifiableMap(
            strategy -> strategy.code,
            Function.identity()
        ));
  }

  GenerationType(String code) {
    this.code = code;
  }

  public String getCode() {
    return code;
  }

  // The Map Method: Safe lookup by string code
  public static Optional<GenerationType> fromCode(String code) {
    return Optional.ofNullable(ENUM_MAP.get(code));
  }

}
