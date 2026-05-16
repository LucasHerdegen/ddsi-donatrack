package com.donatrack.serviciodonaciones.dtos;

import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor
@Getter
public class BienDto
{
  private final String descripcion;
  private final String foto;
  private final String magnitud;
  private final int cantidad;
  private final Subcategoria subcategoria;
  private final boolean perecedero;
  private final boolean esNuevo;
  private final LocalDate fechaVencimiento;
}
