package com.donatrack.servicioincentivos.domain.mision;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Insignia {
  private Long id;
  private final String nombre;
  private final String descripcion;
  private final String foto;
  private boolean visible;
}
