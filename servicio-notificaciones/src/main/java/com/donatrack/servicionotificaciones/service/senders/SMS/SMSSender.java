package com.donatrack.servicionotificaciones.service.senders.SMS;

import com.donatrack.servicionotificaciones.domain.Mensaje;

public interface SMSSender {
  void enviar(String telefono, Mensaje mensaje, Long notificacionId);
}
