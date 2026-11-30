package com.donatrack.serviciodonaciones.dtos.bienes;

import com.donatrack.serviciodonaciones.dtos.categorias.SubcategoriaDto;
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
  private final SubcategoriaDto subcategoria;
  private final boolean perecedero;
  private final boolean esNuevo;
  private final LocalDate fechaVencimiento;
}
