package com.donatrack.serviciologistica.services;

import java.util.List;
import java.util.Set;

public interface EstadoRutasService {
  void registrarSolicitud(String requestId, String estado);

  default void registrarSolicitud(String requestId, String estado, List<Long> entregaIds) {
    registrarSolicitud(requestId, estado);
  }

  String obtenerEstado(String requestId);

  void actualizarEstado(String requestId, String nuevoEstado);

  default Set<Long> obtenerEntregasEnPlanificacionPendiente() {
    return Set.of();
  }
}
