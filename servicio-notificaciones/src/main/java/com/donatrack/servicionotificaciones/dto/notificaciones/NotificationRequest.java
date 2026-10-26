package com.donatrack.servicionotificaciones.dto.notificaciones;

public record NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje, String email, String telefono)
{
  public NotificationRequest(Long idUsuario, TipoUser tipo, String mensaje)
  {
    this(idUsuario, tipo, mensaje, null, null);
  }
}
