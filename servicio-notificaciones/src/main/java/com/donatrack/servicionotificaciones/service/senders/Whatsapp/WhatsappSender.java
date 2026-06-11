package com.donatrack.servicionotificaciones.service.senders.Whatsapp;

import com.donatrack.servicionotificaciones.domain.Mensaje;

public interface WhatsappSender {
  void enviar(String telefono, Mensaje mensaje, Long notificacionId);
}
