package com.donatrack.serviciologistica.dtos.bienes;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BienDto {

  private final String descripcion;
  private final String magnitud;
  private final int cantidad;

  @JsonCreator
  public BienDto(
      @JsonProperty("descripcion") String descripcion,
      @JsonProperty("magnitud") String magnitud,
      @JsonProperty("cantidad") int cantidad) {
    this.descripcion = descripcion;
    this.magnitud = magnitud;
    this.cantidad = cantidad;
  }
}
