package com.donatrack.serviciodonaciones.events;

public record NotificacionBienvenidaEvent(Long idUsuario, String mensaje, String email, String telefono)
{
  public NotificacionBienvenidaEvent(Long idUsuario, String mensaje)
  {
    this(idUsuario, mensaje, null, null);
  }
}
