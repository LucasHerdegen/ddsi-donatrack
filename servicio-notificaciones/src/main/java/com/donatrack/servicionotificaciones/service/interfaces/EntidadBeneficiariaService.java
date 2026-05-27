package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;

public interface EntidadBeneficiariaService {
  void crearAsignacion(NotificacionAsignacionRequest asignacion);
}
