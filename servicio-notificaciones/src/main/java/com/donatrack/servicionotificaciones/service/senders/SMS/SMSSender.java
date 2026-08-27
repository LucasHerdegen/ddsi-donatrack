package com.donatrack.servicionotificaciones.service.senders.SMS;

public interface SMSSender
{
  void enviar(String telefono, String mensaje, Long notificacionId);
}
