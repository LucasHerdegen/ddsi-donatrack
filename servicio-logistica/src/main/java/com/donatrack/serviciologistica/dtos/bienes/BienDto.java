package com.donatrack.serviciologistica.dtos.bienes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class BienDto {
  private final String descripcion;
  private final String magnitud;
  private final int cantidad;
}
