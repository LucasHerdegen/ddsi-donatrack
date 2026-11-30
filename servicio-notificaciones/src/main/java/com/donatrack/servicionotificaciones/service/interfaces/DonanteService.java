package com.donatrack.servicionotificaciones.service.interfaces;

import com.donatrack.servicionotificaciones.dto.notificaciones.*;

public interface DonanteService {
  void notificarDonacion(NotificacionDonacionRequest donacionRequest);
  void notificarAsignacion(NotificacionAsignacionRequest asignacionRequest);
  void notificarMisionCumplida(NotificacionMisionRequest misionRequest);
  void notificarCambioCategoria(NotificacionCategoriaRequest categoriaRequest);
  void notificarInactivos();
  void notificarEntrega(NotificacionEntregaRealizada notificacion);
  void notificarEntregaFallida(NotificacionEntregaFallida notificacion);
  void notificarEnTraslado(NotificacionEntregaEnTraslado event);
}
