package com.donatrack.servicionotificaciones.service.outbox;

import com.donatrack.servicionotificaciones.domain.OutboxNotificacion.EstadoOutbox;
import com.donatrack.servicionotificaciones.domain.OutboxNotificacion;
import com.donatrack.servicionotificaciones.domain.TipoContacto;
import com.donatrack.servicionotificaciones.exceptions.EnvioPermanenteException;
import com.donatrack.servicionotificaciones.repositories.OutboxNotificacionRepository;
import com.donatrack.servicionotificaciones.service.notificadores.NotificacionEstrategias;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@SuppressFBWarnings(
    value = "EI_EXPOSE_REP2",
    justification = "Dependencias inyectadas por Spring.")
public class OutboxNotificacionDispatcher {

  private static final ZoneId ZONA_ARGENTINA = ZoneId.of("America/Argentina/Buenos_Aires");
  private static final int BATCH_SIZE = 50;
  private static final long BACKOFF_BASE_SEGUNDOS = 30L;
  private static final long MAX_BACKOFF_FACTOR = 60L;

  private final OutboxNotificacionRepository outboxRepository;
  private final Map<TipoContacto, NotificacionEstrategias> estrategias =
      new EnumMap<>(TipoContacto.class);

  public OutboxNotificacionDispatcher(
      OutboxNotificacionRepository outboxRepository,
      List<NotificacionEstrategias> listaEstrategias) {
    this.outboxRepository = outboxRepository;
    if (listaEstrategias != null) {
      listaEstrategias.forEach(
          estrategia -> this.estrategias.put(estrategia.obtenerRegistro(), estrategia));
    }
  }

  @Scheduled(fixedDelayString = "${donatrack.outbox.poll-interval-ms:3000}")
  @Transactional
  public void procesarOutbox() {
    LocalDateTime ahora = LocalDateTime.now(ZONA_ARGENTINA);
    List<OutboxNotificacion> pendientes =
        outboxRepository.obtenerLotePendientesConLock(ahora, BATCH_SIZE);

    if (pendientes.isEmpty()) {
      return;
    }

    log.debug("Procesando lote de {} notificaciones del Outbox", pendientes.size());
    for (OutboxNotificacion outbox : pendientes) {
      despachar(outbox);
    }
  }

  public void despachar(OutboxNotificacion outbox) {
    NotificacionEstrategias estrategia = estrategias.get(outbox.getTipoContacto());

    if (estrategia == null) {
      log.error("No existe estrategia configurada para medio {}", outbox.getTipoContacto());
      outbox.setEstado(EstadoOutbox.FALLIDO);
      outbox.setErrorDetalle("Estrategia no configurada para canal " + outbox.getTipoContacto());
      outbox.setFechaActualizacion(LocalDateTime.now(ZONA_ARGENTINA));
      outboxRepository.save(outbox);
      return;
    }

    try {
      estrategia.enviar(
          outbox.getDestinatario(),
          outbox.getMensaje(),
          outbox.getNotificacionId());

      outbox.setEstado(EstadoOutbox.ENVIADO);
      outbox.setFechaActualizacion(LocalDateTime.now(ZONA_ARGENTINA));
      outboxRepository.save(outbox);
      log.info(
          "Notificación {} despachada exitosamente vía {}",
          outbox.getNotificacionId(),
          outbox.getTipoContacto());

    } catch (EnvioPermanenteException ex) {
      outbox.setIntentos(outbox.getIntentos() + 1);
      outbox.setEstado(EstadoOutbox.FALLIDO);
      outbox.setErrorDetalle(ex.getMessage());
      outbox.setFechaActualizacion(LocalDateTime.now(ZONA_ARGENTINA));
      outboxRepository.save(outbox);
      log.warn(
          "Fallo permanente en despacho de notificación {}. Marcada como FALLIDO sin reintento: {}",
          outbox.getNotificacionId(),
          ex.getMessage());

    } catch (Exception ex) {
      int nuevoIntento = outbox.getIntentos() + 1;
      outbox.setIntentos(nuevoIntento);
      outbox.setErrorDetalle(ex.getMessage());
      outbox.setFechaActualizacion(LocalDateTime.now(ZONA_ARGENTINA));

      if (nuevoIntento >= outbox.getMaxIntentos()) {
        log.error(
            "Notificación {} superó el límite de reintentos ({}). Marcada como FALLIDO: {}",
            outbox.getNotificacionId(),
            outbox.getMaxIntentos(),
            ex.getMessage());
        outbox.setEstado(EstadoOutbox.FALLIDO);
      } else {
        long factor = Math.min(1L << (nuevoIntento - 1), MAX_BACKOFF_FACTOR);
        long segundosEspera = BACKOFF_BASE_SEGUNDOS * factor;
        outbox.setProximoIntento(LocalDateTime.now(ZONA_ARGENTINA).plusSeconds(segundosEspera));
        log.warn(
            "Fallo temporal en despacho de notificación {}. Reintento {} en {}s: {}",
            outbox.getNotificacionId(),
            nuevoIntento,
            segundosEspera,
            ex.getMessage());
      }
      outboxRepository.save(outbox);
    }
  }

  @Scheduled(cron = "${donatrack.outbox.cleanup-cron:0 0 3 * * *}")
  @Transactional
  public void purgarEnviadosAntiguos() {
    LocalDateTime limite = LocalDateTime.now(ZONA_ARGENTINA).minusDays(7);
    int eliminados = outboxRepository.purgarPorEstadoYFechaAnterior(EstadoOutbox.ENVIADO, limite);
    if (eliminados > 0) {
      log.info("Purgados {} registros antiguos de Outbox en estado ENVIADO", eliminados);
    }
  }
}
