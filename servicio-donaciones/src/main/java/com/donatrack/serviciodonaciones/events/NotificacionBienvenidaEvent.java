package com.donatrack.serviciodonaciones.events;

public record NotificacionBienvenidaEvent(
    Long idUsuario,
    String mensaje,
    String email,
    String telefono,
    boolean origenMasivo) {

  public NotificacionBienvenidaEvent(Long idUsuario, String mensaje) {
    this(idUsuario, mensaje, null, null, false);
  }

  public NotificacionBienvenidaEvent(
      Long idUsuario, String mensaje, String email, String telefono) {
    this(idUsuario, mensaje, email, telefono, false);
  }

  @Override
  public String toString() {
    return "NotificacionBienvenidaEvent[idUsuario=" + idUsuario + ", email=" + email
        + ", origenMasivo=" + origenMasivo + ", mensaje=[REDACTED]]";
  }
}
