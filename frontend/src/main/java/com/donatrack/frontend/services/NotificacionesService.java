package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.NotificacionDto;
import java.util.List;

public interface NotificacionesService {
  List<NotificacionDto> obtenerNotificaciones();
  List<NotificacionDto> obtenerNotificaciones(Long idDonante);
  void marcarComoLeida(Long idNotificacion);
  void marcarTodasComoLeidas(Long idDonante);
  boolean tieneNotificacionesSinLeer(Long idDonante);
}
