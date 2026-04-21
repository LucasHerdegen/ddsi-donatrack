package com.donatrack.serviciodonaciones.domain.donaciones;

/**
 * Interfaz que agrupa tanto bienes perecederos como no perecederos.
 */
public interface Caducidad {
  /**
   * Obtiene informacion de la caducidad.
   *
   * @return informacion del bien.
   */
  String obtenerInformacion();

  /**
   * Obtiene la vigencia del bien.
   *
   * @return vigencia del bien.
   */
  boolean esVigente();
}
