package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.Mensaje;
import com.donatrack.servicionotificaciones.domain.TipoContacto;

public interface NotificacionEstrategias {

  void enviar(String telefono, Mensaje mensaje, Long notificacionId);
  TipoContacto obtenerRegistro();
}
