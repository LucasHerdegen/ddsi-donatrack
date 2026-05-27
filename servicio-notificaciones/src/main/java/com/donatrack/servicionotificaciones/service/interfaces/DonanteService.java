package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionCategoriaRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionDonacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionMisionRequest;

public interface DonanteService {
  void notificarDonacion(NotificacionDonacionRequest donacionRequest);
  void notificarAsignacion(NotificacionAsignacionRequest asignacionRequest);
  void notificarMisionCumplida(NotificacionMisionRequest misionRequest);
  void notificarCambioCategoria(NotificacionCategoriaRequest categoriaRequest);
  void notificarInactivos();
}
