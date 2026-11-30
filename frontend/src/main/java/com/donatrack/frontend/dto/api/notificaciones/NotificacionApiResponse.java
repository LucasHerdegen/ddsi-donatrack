package com.donatrack.frontend.dto.api.notificaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificacionApiResponse(
    Long id,
    String medio,
    String fechaCreacion,
    String contenido,
    String tituloMensaje,
    boolean leida
) {
  public NotificacionApiResponse(
      String medio,
      String fechaCreacion,
      String contenido,
      String tituloMensaje
  ) {
    this(null, medio, fechaCreacion, contenido, tituloMensaje, false);
  }
}
