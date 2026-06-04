package com.donatrack.serviciodonaciones.dtos.donacionSegmentada;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RegistroEstadoDto
{
  private String nombre;
  private LocalDateTime fecha;
}
