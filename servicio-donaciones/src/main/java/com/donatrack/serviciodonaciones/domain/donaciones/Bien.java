package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class Bien
{
  private String descripcion;
  private String foto;
  private String magnitud;
  private int cantidad;
  private Subcategoria subcategoria;
  private boolean perecedero;
  private boolean esNuevo;
  private LocalDate fechaVencimiento;

  public boolean esVigente()
  {
    return !LocalDate.now().isBefore(this.fechaVencimiento);
  }
}
