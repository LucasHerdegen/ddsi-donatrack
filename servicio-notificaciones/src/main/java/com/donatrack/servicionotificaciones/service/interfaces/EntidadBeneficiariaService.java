package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionAsignacionRequest;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaFallida;
import com.donatrack.servicionotificaciones.dto.notificaciones.NotificacionEntregaRealizada;

public interface EntidadBeneficiariaService {
  void crearAsignacion(NotificacionAsignacionRequest asignacion);
  void notificarEntrega(NotificacionEntregaRealizada notificacion);
  void notificarEntregaFallida(NotificacionEntregaFallida notificacion);
}
