package com.donatrack.frontend.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

@Component
public class StringToLongConverter implements Converter<String, Long> {

  @Override
  @Nullable
  public Long convert(String source) {
    if (source == null || source.isBlank()) {
      return null;
    }
    String clean = source.replace("__", "").trim();
    try {
      return Long.parseLong(clean);
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
