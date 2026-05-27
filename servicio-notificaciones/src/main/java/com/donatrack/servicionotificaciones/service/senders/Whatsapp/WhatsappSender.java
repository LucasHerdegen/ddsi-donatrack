package com.donatrack.servicionotificaciones.service.senders.Whatsapp;

public interface WhatsappSender {
  void enviar(String telefono, String mensaje, Long notificacionId);
}
