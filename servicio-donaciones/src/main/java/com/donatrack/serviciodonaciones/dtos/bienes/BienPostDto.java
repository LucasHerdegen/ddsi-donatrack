package com.donatrack.serviciodonaciones.dtos.bienes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor
@Getter
public class BienPostDto
{
  private final String descripcion;
  private final String foto;
  private final String magnitud;
  private final int cantidad;
  private final String subcategoria;
  private final boolean perecedero;
  private final boolean esNuevo;
  private final LocalDate fechaVencimiento;
}
