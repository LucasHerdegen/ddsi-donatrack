package com.donatrack.serviciodonaciones.events;

public record NotificacionBienvenidaEvent(
    Long idUsuario, String mensaje, String email, String telefono) {

  public NotificacionBienvenidaEvent(Long idUsuario, String mensaje) {
    this(idUsuario, mensaje, null, null);
  }

  @Override
  public String toString() {
    return "NotificacionBienvenidaEvent[idUsuario=" + idUsuario + ", email=" + email
        + ", mensaje=[REDACTED]]";
  }
}
