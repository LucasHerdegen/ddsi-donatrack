package com.donatrack.servicionotificaciones.service.notificadores;

import com.donatrack.servicionotificaciones.domain.TipoContacto;

public interface NotificacionEstrategias
{

  void enviar(String telefono, String mensaje, Long notificacionId);

  TipoContacto obtenerRegistro();
}
