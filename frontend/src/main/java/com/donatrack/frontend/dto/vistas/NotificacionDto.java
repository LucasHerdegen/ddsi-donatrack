package com.donatrack.frontend.dto.vistas;

import java.util.Locale;

public record NotificacionDto(
    Long id,
    String titulo,
    String mensaje,
    String tiempo,
    boolean leida,
    String tipo // "MISION", "DONACION", "INFO"
) {
  public NotificacionDto(String titulo, String mensaje) {
    this(null, titulo, mensaje, null, false, "INFO");
  }

  public String contenido() {
    return mensaje;
  }

  public String tituloMensaje() {
    return titulo;
  }

  public String tipoLegible() {
    if (tipo == null || tipo.isBlank()) {
      return "Notificación";
    }
    return switch (tipo.trim().toUpperCase(Locale.ROOT)) {
      case "DONACION" -> "Donación";
      case "MISION" -> "Misión";
      case "INFO" -> "Información";
      default -> "Notificación";
    };
  }
}
