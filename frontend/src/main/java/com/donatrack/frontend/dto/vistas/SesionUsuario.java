package com.donatrack.frontend.dto.vistas;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

public record SesionUsuario(
    Long id,
    String username,
    String rol,
    String token
) implements Serializable {

  @Serial
  private static final long serialVersionUID = 1L;

  public String rolLegible() {
    if (rol == null || rol.isBlank()) {
      return "";
    }
    String normalizado = rol.trim().replaceFirst("^ROLE_", "").toUpperCase(Locale.ROOT);
    return switch (normalizado) {
      case "ADMIN", "ADMINISTRADOR" -> "Administrador";
      case "DONANTE" -> "Donante";
      case "ENTIDAD_BENEFICIARIA" -> "Entidad Beneficiaria";
      case "CHOFER" -> "Chofer";
      default -> rol;
    };
  }
}
