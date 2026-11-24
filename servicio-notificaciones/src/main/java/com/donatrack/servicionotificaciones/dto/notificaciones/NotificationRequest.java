package com.donatrack.servicionotificaciones.dto.notificaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificationRequest(
    Long idUsuario,
    TipoUser tipo,
    String mensaje,
    String email,
    String telefono,
    Boolean origenMasivo) {

  public NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje) {
    this(idUsuario, tipo, mensaje, null, null, false);
  }

  public NotificationRequest(
      Long idUsuario, TipoUser tipo, String mensaje, String email, String telefono) {
    this(idUsuario, tipo, mensaje, email, telefono, false);
  }
}
