package com.donatrack.servicionotificaciones.service.senders.Email;

public interface EmailSender
{
  void enviar(String email, String mensaje, Long notificacionId);
}
