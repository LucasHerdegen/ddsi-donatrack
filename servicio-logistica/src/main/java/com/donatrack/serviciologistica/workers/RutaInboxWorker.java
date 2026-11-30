package com.donatrack.serviciologistica.workers;

import com.donatrack.serviciologistica.domain.inbox.EstadoInbox;
import com.donatrack.serviciologistica.domain.inbox.RutaInbox;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookBase;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.RutaInboxRepository;
import com.donatrack.serviciologistica.services.RutasService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "ObjectMapper es un componente singleton administrado por Spring"
)
public class RutaInboxWorker {

  private static final int LIMITE_LOTE = 20;
  private static final int RETRASO_BASE_SEGUNDOS = 30;
  private static final int RETRASO_MAXIMO_SEGUNDOS = 900;
  private static final int DIAS_RETENCION_PURGA = 7;

  private final RutaInboxRepository inboxRepository;
  private final RutasService rutasService;
  private final ObjectMapper objectMapper;

  public RutaInboxWorker(
      RutaInboxRepository inboxRepository,
      RutasService rutasService,
      ObjectMapper objectMapper) {
    this.inboxRepository = inboxRepository;
    this.rutasService = rutasService;
    this.objectMapper = objectMapper;
  }

  @Scheduled(fixedDelayString = "${inbox.rutas.fixed-delay:3000}")
  public void procesarInbox() {
    LocalDateTime ahora = LocalDateTime.now();
    List<RutaInbox> pendientes = this.inboxRepository.buscarPendientes(ahora, LIMITE_LOTE);
    if (pendientes.isEmpty()) {
      return;
    }

    for (RutaInbox item : pendientes) {
      RutaInbox bloqueado = this.inboxRepository.bloquearParaProcesar(item.getId());
      if (bloqueado == null) {
        // Bloqueado o procesado concurrentemente por otra instancia
        continue;
      }
      procesarRegistro(bloqueado);
    }
  }

  public void procesarRegistro(RutaInbox item) {
    try {
      RequestWebhookBase requestWebhookBase = this.objectMapper.readValue(
          item.getPayload(), RequestWebhookBase.class);

      if (requestWebhookBase instanceof RequestWebhookError errorRequest) {
        this.rutasService.gestionarRutasErroneas(errorRequest);
      } else if (requestWebhookBase instanceof RequestWebhookSuccess successRequest) {
        this.rutasService.gestionarRutasExitosas(successRequest);
      } else {
        log.warn("Tipo de evento no reconocido en inbox para requestId: {}", item.getRequestId());
      }

      item.setEstado(EstadoInbox.PROCESADO);
      item.setFechaProcesamiento(LocalDateTime.now());
      item.setUltimoError(null);
      this.inboxRepository.actualizar(item);
      log.info("Mensaje de inbox procesado exitosamente para requestId: {}", item.getRequestId());
    } catch (JsonProcessingException e) {
      item.setEstado(EstadoInbox.FALLIDO);
      item.setUltimoError("JSON invalido o corrupto: " + e.getMessage());
      this.inboxRepository.actualizar(item);
      log.error(
          "Payload corrupto en inbox para requestId {}. Marcado inmediatamente como FALLIDO",
          item.getRequestId(), e);
    } catch (RuntimeException e) {
      int nuevosIntentos = item.getIntentos() + 1;
      item.setIntentos(nuevosIntentos);
      item.setUltimoError(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());

      if (nuevosIntentos >= item.getMaxIntentos()) {
        item.setEstado(EstadoInbox.FALLIDO);
        log.error(
            "Mensaje de inbox requestId {} alcanzo maximo de intentos ({}) y se marca como FALLIDO",
            item.getRequestId(), item.getMaxIntentos(), e);
      } else {
        long delaySegundos = calcularBackoff(nuevosIntentos);
        item.setEstado(EstadoInbox.PENDIENTE);
        item.setProximoIntento(LocalDateTime.now().plusSeconds(delaySegundos));
        log.warn(
            "Fallo temporal procesando inbox requestId {}. Reintento {} programado en {} segundos",
            item.getRequestId(), nuevosIntentos, delaySegundos, e);
      }
      this.inboxRepository.actualizar(item);
    }
  }

  private long calcularBackoff(int intento) {
    long factor = 1L << Math.min(intento - 1, 10);
    long delay = RETRASO_BASE_SEGUNDOS * factor;
    return Math.min(delay, RETRASO_MAXIMO_SEGUNDOS);
  }

  @Scheduled(cron = "${inbox.rutas.purge-cron:0 0 3 * * *}")
  public void purgarMensajesAntiguos() {
    LocalDateTime limite = LocalDateTime.now().minusDays(DIAS_RETENCION_PURGA);
    this.inboxRepository.purgarProcesadosAnterioresA(limite);
  }
}
