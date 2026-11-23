package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.notificaciones.NotificacionApiResponse;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.exceptions.BackendNoDisponibleException;
import com.donatrack.frontend.services.NotificacionesService;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class NotificacionesServiceImplem implements NotificacionesService {

  private static final Logger log = LoggerFactory.getLogger(NotificacionesServiceImplem.class);
  private static final ZoneId ZONA_ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");

  private final RestClient restClient;

  public NotificacionesServiceImplem(RestClient restClient) {
    this.restClient = restClient;
  }

  @Override
  public List<NotificacionDto> obtenerNotificaciones() {
    return List.of();
  }

  @Override
  public List<NotificacionDto> obtenerNotificaciones(Long idDonante) {
    if (idDonante == null) {
      return List.of();
    }

    try {
      NotificacionApiResponse[] response = restClient.post()
          .uri("/api/notificaciones/{id}", idDonante)
          .retrieve()
          .body(NotificacionApiResponse[].class);

      if (response == null) {
        return List.of();
      }

      return Arrays.stream(response)
          .map(r -> new NotificacionDto(
              r.id(),
              r.tituloMensaje(),
              r.contenido(),
              formatearFecha(r.fechaCreacion()),
              r.leida(),
              "INFO"
          ))
          .toList();
    } catch (RestClientException e) {
      try {
        NotificacionApiResponse[] response = restClient.get()
            .uri("/api/notificaciones/{id}", idDonante)
            .retrieve()
            .body(NotificacionApiResponse[].class);

        if (response == null) {
          return List.of();
        }

        return Arrays.stream(response)
            .map(r -> new NotificacionDto(
                r.id(),
                r.tituloMensaje(),
                r.contenido(),
                formatearFecha(r.fechaCreacion()),
                r.leida(),
                "INFO"
            ))
            .toList();
      } catch (RestClientException ignored) {
        return List.of();
      }
    }
  }

  @Override
  public void marcarComoLeida(Long idNotificacion) {
    if (idNotificacion == null) {
      return;
    }
    try {
      restClient.post()
          .uri("/api/notificaciones/{id}/leer", idNotificacion)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientException e) {
      log.warn(
          "No se pudo marcar como leída la notificación {}: {}",
          idNotificacion,
          e.getMessage());
      throw new BackendNoDisponibleException(
          "No pudimos actualizar tus notificaciones en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
  }

  @Override
  public void marcarTodasComoLeidas(Long idDonante) {
    if (idDonante == null) {
      return;
    }
    try {
      restClient.post()
          .uri("/api/notificaciones/usuario/{usuarioId}/leer-todas", idDonante)
          .retrieve()
          .toBodilessEntity();
    } catch (RestClientException e) {
      log.warn(
          "No se pudieron marcar todas como leídas para usuario {}: {}",
          idDonante,
          e.getMessage());
      throw new BackendNoDisponibleException(
          "No pudimos actualizar tus notificaciones en este momento. "
              + "Probá nuevamente en unos instantes.");
    }
  }

  @Override
  public boolean tieneNotificacionesSinLeer(Long idDonante) {
    if (idDonante == null) {
      return false;
    }
    return obtenerNotificaciones(idDonante).stream().anyMatch(n -> !n.leida());
  }

  private String formatearFecha(String fechaStr) {
    if (fechaStr == null || fechaStr.isBlank()) {
      return "";
    }
    try {
      TemporalAccessor ta = DateTimeFormatter.ISO_DATE_TIME.parseBest(fechaStr, Instant::from, LocalDateTime::from);
      if (ta instanceof Instant instant) {
        return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZONA_ARGENTINA)
            .format(instant);
      } else if (ta instanceof LocalDateTime ldt) {
        return ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
      }
    } catch (DateTimeException ignored) {
    }
    return fechaStr;
  }
}

