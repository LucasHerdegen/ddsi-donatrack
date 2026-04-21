package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.AllArgsConstructor;

/**
 * Representa un bien no perecedero como parte del sistema de donaciones.
 * Implementa la interfaz Caducidad para garantizar que provee información
 * sobre la caducidad y la vigencia del bien.
 */
@AllArgsConstructor
public class NoPerecedero implements Caducidad {
  private boolean esNuevo;

  /**
   * Obtiene informacion de la caducidad.
   *
   * @return informacion del bien.
   */
  @Override
  public String obtenerInformacion() {
    return "Estado: " + (esNuevo ? "Nuevo" : "Usado");
  }

  /**
   * Obtiene la vigencia del bien.
   *
   * @return vigencia del bien.
   */
  @Override
  public boolean esVigente() {
    return true;
  }
}
