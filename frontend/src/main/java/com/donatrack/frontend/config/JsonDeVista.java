package com.donatrack.frontend.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import org.springframework.stereotype.Component;

@Component
public class JsonDeVista {

  private final ObjectWriter writer;

  public JsonDeVista(ObjectMapper objectMapper) {
    this.writer = objectMapper.writer();
  }

  public String de(Object valor) {
    try {
      return this.writer.writeValueAsString(valor);
    } catch (JsonProcessingException e) {
      return "[]";
    }
  }
}
