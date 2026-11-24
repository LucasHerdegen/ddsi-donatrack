package com.donatrack.servicioincentivos.listeners;

import com.donatrack.servicioincentivos.dto.DonacionAsignadaEvento;
import com.donatrack.servicioincentivos.dto.DonacionEntregadaRequest;
import com.donatrack.servicioincentivos.dto.DonacionEventoRequest;
import com.donatrack.servicioincentivos.dto.DonacionFallidaEvento;
import com.donatrack.servicioincentivos.dto.DonanteActualizadoEvento;
import com.donatrack.servicioincentivos.dto.UsuarioRegistradoEvento;
import com.donatrack.servicioincentivos.services.DonacionService;
import com.donatrack.servicioincentivos.services.DonanteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class IncentivosListener {

  private static final Logger log = LoggerFactory.getLogger(IncentivosListener.class);
  private static final int CANTIDAD_CANDADOS_DONANTE = 256;

  private final DonacionService donacionService;
  private final DonanteService donanteService;
  private final Object[] candadosDonante = crearCandados();

  public IncentivosListener(DonacionService donacionService, DonanteService donanteService) {
    this.donacionService = donacionService;
    this.donanteService = donanteService;
  }

  private static Object[] crearCandados() {
    Object[] candados = new Object[CANTIDAD_CANDADOS_DONANTE];
    for (int i = 0; i < candados.length; i++) {
      candados[i] = new Object();
    }
    return candados;
  }

  private Object candadoPara(Long donanteId) {
    int indice = Math.floorMod(Long.hashCode(donanteId), candadosDonante.length);
    return candadosDonante[indice];
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.usuario-registrado}",
      concurrency = "${donatrack.rabbitmq.usuario-registrado.concurrency:4-8}")
  public void onUsuarioRegistrado(UsuarioRegistradoEvento evento) {
    if (evento == null || evento.id() == null) {
      return;
    }
    log.debug("Recibido evento de usuario registrado: id={}", evento.id());
    synchronized (candadoPara(evento.id())) {
      try {
        donanteService.registrarDonante(evento);
      } catch (DataIntegrityViolationException e) {
        log.debug("Donante {} ya registrado concurrentemente en incentivos.", evento.id());
      } catch (Exception e) {
        log.error("Error al registrar el donante en incentivos: {}", e.getMessage());
      }
    }
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.donante-actualizado}",
      concurrency = "${donatrack.rabbitmq.donante-actualizado.concurrency:4-8}")
  public void onDonanteActualizado(DonanteActualizadoEvento evento) {
    if (evento == null || evento.donanteId() == null) {
      return;
    }
    log.debug("Recibido evento donante.actualizado: id={}", evento.donanteId());
    synchronized (candadoPara(evento.donanteId())) {
      try {
        donanteService.actualizarNombreDonante(evento.donanteId(), evento.nombre());
      } catch (DataIntegrityViolationException e) {
        log.debug(
            "Colisión concurrente creando donante {} en incentivos; reintentando actualización.",
            evento.donanteId());
        try {
          donanteService.actualizarNombreDonante(evento.donanteId(), evento.nombre());
        } catch (Exception retryEx) {
          log.error(
              "Error al actualizar nombre de donante {} en incentivos: {}",
              evento.donanteId(),
              retryEx.getMessage());
        }
      } catch (Exception e) {
        log.error("Error al actualizar nombre de donante en incentivos: {}", e.getMessage());
      }
    }
  }

  @RabbitListener(queues = "${donatrack.events.queues.nueva-donacion}")
  public void onNuevaDonacion(DonacionEventoRequest request) {
    log.info("Recibido evento de nueva donación: {}", request);
    try {
      donacionService.procesarEventoDonacion(request);
    } catch (Exception e) {
      log.error("Error al procesar nueva donación: {}", e.getMessage());
    }
  }

  @RabbitListener(queues = "${donatrack.events.queues.donacion-asignada}")
  public void onDonacionAsignada(DonacionAsignadaEvento evento) {
    log.info("Recibido evento de donación asignada: {}", evento);
    try {
      donacionService.procesarDonacionAsignada(evento);
    } catch (Exception e) {
      log.error("Error al procesar donación asignada: {}", e.getMessage());
    }
  }

  @RabbitListener(queues = "${donatrack.events.queues.nueva-entrega}")
  public void onDonacionEntregada(DonacionEntregadaRequest request) {
    log.info("Recibido evento de donación entregada: {}", request);
    try {
      donacionService.procesarDonacionEntregada(request.donacionId(), request);
    } catch (Exception e) {
      log.error("Error al procesar donación entregada: {}", e.getMessage());
    }
  }

  @RabbitListener(
      queues = "${donatrack.events.queues.donacion-fallida:incentivos.donacion.fallida.queue}")
  public void onDonacionFallida(DonacionFallidaEvento evento) {
    log.info("Recibido evento de donación fallida: {}", evento);
    try {
      donacionService.procesarDonacionFallida(evento);
    } catch (Exception e) {
      log.error("Error al procesar donación fallida: {}", e.getMessage());
    }
  }
}
