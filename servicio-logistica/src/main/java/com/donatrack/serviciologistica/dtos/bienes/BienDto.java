package com.donatrack.serviciologistica.dtos.bienes;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BienDto {

  private final String descripcion;
  private final String magnitud;
  private final int cantidad;
}
