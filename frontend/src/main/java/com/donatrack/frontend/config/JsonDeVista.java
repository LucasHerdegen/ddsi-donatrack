package com.donatrack.frontend.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class JsonDeVista {

  private final ObjectMapper objectMapper;

  public JsonDeVista(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public String de(Object valor) {
    try {
      return this.objectMapper.writeValueAsString(valor);
    } catch (JsonProcessingException e) {
      return "[]";
    }
  }
}
