package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.api.notificaciones.NotificacionApiResponse;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.services.NotificacionesService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.Arrays;
import java.util.List;

@Service
public class NotificacionesServiceImplem implements NotificacionesService {

  private final RestClient restClient;

  public NotificacionesServiceImplem(@Qualifier("restClientNotificaciones") RestClient restClient) {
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
    } catch (RestClientException ignored) {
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
    } catch (RestClientException ignored) {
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
            .withZone(ZoneId.systemDefault())
            .format(instant);
      } else if (ta instanceof LocalDateTime ldt) {
        return ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
      }
    } catch (DateTimeException ignored) {
    }
    return fechaStr;
  }
}

