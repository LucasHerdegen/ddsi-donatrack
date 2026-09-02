package com.donatrack.serviciologistica.dtos.camiones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class CamionDto {
  private final Long id;
  private final double volumen;
  private final double capacidadCarga;
  private final double altura;
  private final String patente;
}
