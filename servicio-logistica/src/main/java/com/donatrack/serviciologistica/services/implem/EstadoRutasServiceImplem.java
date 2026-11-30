package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.services.EstadoRutasService;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class EstadoRutasServiceImplem implements EstadoRutasService {
  private static final Duration TTL_PLANIFICACION_EN_VUELO = Duration.ofMinutes(15);

  private final Map<String, String> memoriaEstados = new ConcurrentHashMap<>();
  private final Map<String, SolicitudEnVuelo> solicitudesEnVuelo = new ConcurrentHashMap<>();

  @Override
  public void registrarSolicitud(String requestId, String estado) {
    registrarSolicitud(requestId, estado, List.of());
  }

  @Override
  public void registrarSolicitud(String requestId, String estado, List<Long> entregaIds) {
    if (requestId == null || requestId.isBlank()) {
      return;
    }
    memoriaEstados.put(requestId, estado);
    if (esEstadoTerminal(estado) || entregaIds == null || entregaIds.isEmpty()) {
      solicitudesEnVuelo.remove(requestId);
      return;
    }
    List<Long> idsLimpios = entregaIds.stream()
        .filter(Objects::nonNull)
        .distinct()
        .toList();
    if (!idsLimpios.isEmpty()) {
      solicitudesEnVuelo.put(
          requestId,
          new SolicitudEnVuelo(idsLimpios, Instant.now().plus(TTL_PLANIFICACION_EN_VUELO)));
    }
  }

  @Override
  public String obtenerEstado(String requestId) {
    return memoriaEstados.get(requestId);
  }

  @Override
  public void actualizarEstado(String requestId, String nuevoEstado) {
    if (requestId == null || requestId.isBlank()) {
      return;
    }
    if (memoriaEstados.containsKey(requestId)) {
      memoriaEstados.put(requestId, nuevoEstado);
    }
    if (esEstadoTerminal(nuevoEstado)) {
      solicitudesEnVuelo.remove(requestId);
    }
  }

  @Override
  public Set<Long> obtenerEntregasEnPlanificacionPendiente() {
    Instant ahora = Instant.now();
    Set<Long> pendientes = new HashSet<>();
    for (Map.Entry<String, SolicitudEnVuelo> entry : solicitudesEnVuelo.entrySet()) {
      SolicitudEnVuelo solicitud = entry.getValue();
      if (solicitud == null || ahora.isAfter(solicitud.expiraEn())) {
        solicitudesEnVuelo.remove(entry.getKey());
      } else {
        pendientes.addAll(solicitud.entregaIds());
      }
    }
    return Set.copyOf(pendientes);
  }

  private boolean esEstadoTerminal(String estado) {
    if (estado == null) {
      return false;
    }
    String normalizado = estado.trim().toUpperCase(Locale.ROOT);
    return "COMPLETED".equals(normalizado) || "FAILED".equals(normalizado);
  }

  private record SolicitudEnVuelo(List<Long> entregaIds, Instant expiraEn) {
    private SolicitudEnVuelo {
      entregaIds = List.copyOf(entregaIds);
    }

    @Override
    public List<Long> entregaIds() {
      return List.copyOf(entregaIds);
    }
  }
}
