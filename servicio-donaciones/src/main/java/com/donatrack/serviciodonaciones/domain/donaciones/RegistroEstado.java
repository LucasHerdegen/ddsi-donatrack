package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
public class RegistroEstado
{
  private final String nombre;
  private final LocalDateTime fecha;
}
