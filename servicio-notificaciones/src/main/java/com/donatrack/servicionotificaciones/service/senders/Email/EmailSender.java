package com.donatrack.servicionotificaciones.service.senders.Email;

import com.donatrack.servicionotificaciones.domain.Mensaje;

public interface EmailSender {
  void enviar(String email, Mensaje mensaje, Long notificacionId);
}
