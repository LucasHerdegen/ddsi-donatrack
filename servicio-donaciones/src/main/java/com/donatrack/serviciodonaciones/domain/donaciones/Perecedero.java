package com.donatrack.serviciodonaciones.domain.donaciones;

import java.time.LocalDate;
import lombok.AllArgsConstructor;

/**
 * Representa un bien perecedero dentro del sistema de donaciones.
 * Un bien perecedero cuenta con una fecha de vencimiento, la cual determina
 * su vigencia en base al tiempo.
 * Implementa la interfaz Caducidad para garantizar el acceso a información
 * de caducidad y vigencia del bien.
 */
@AllArgsConstructor
public class Perecedero implements Caducidad {
  private LocalDate fechaVencimiento;

  /**
   * Obtiene informacion de la caducidad.
   *
   * @return informacion del bien.
   */
  @Override
  public String obtenerInformacion() {
    return "";
  }

  /**
   * Obtiene la vigencia del bien.
   *
   * @return vigencia del bien.
   */
  @Override
  public boolean esVigente() {
    return LocalDate.now().isBefore(this.fechaVencimiento);
  }
}
