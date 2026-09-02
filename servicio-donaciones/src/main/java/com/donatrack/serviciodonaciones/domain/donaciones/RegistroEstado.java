package com.donatrack.serviciodonaciones.domain.donaciones;

import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Getter
public class RegistroEstado
{
  private final TipoEstadoDonacion nombre;
  private final LocalDateTime fecha;
}
