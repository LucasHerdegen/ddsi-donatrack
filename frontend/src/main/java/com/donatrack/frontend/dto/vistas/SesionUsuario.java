package com.donatrack.frontend.dto.vistas;

import java.io.Serial;
import java.io.Serializable;

public record SesionUsuario(
    String username,
    String rol,
    String token,
    boolean simulada
) implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;
}
