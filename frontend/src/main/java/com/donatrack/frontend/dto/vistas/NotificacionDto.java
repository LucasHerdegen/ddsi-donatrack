package com.donatrack.frontend.dto.vistas;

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
}
