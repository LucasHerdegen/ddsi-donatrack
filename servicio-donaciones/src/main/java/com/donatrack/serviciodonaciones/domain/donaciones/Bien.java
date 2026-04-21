package com.donatrack.serviciodonaciones.domain.donaciones;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Representa un bien en el sistema de donaciones.
 * Un bien contiene información detallada sobre su descripción, imagen asociada,
 * magnitud, cantidad disponible, su tipo de caducidad y una subcategoría a la que pertenece.
 * Este modelo es utilizado para gestionar y clasificar los bienes dentro del sistema.
 */
@Getter
@AllArgsConstructor
public class Bien {
  private String descripcion;
  private String foto;
  private String magnitud;
  private int cantidad;
  private Caducidad caducidad;
  private Subcategoria subcategoria;
}
