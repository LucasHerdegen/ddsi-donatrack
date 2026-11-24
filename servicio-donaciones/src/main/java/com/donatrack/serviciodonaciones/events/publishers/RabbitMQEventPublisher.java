package com.donatrack.serviciodonaciones.events.publishers;

import com.donatrack.serviciodonaciones.config.RabbitMQConfig;
import com.donatrack.serviciodonaciones.events.CrearUsuarioEvent;
import com.donatrack.serviciodonaciones.events.DonacionAsignadaEvent;
import com.donatrack.serviciodonaciones.events.DonacionCreadaEvent;
import com.donatrack.serviciodonaciones.events.DonanteActualizadoEvent;
import com.donatrack.serviciodonaciones.events.DonanteContactoActualizadoEvent;
import com.donatrack.serviciodonaciones.events.DonanteInactivoEvent;
import com.donatrack.serviciodonaciones.events.NotificacionBienvenidaEvent;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventPublisher {

  private final RabbitTemplate rabbitTemplate;

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonacionCreada(DonacionCreadaEvent event) {
    log.info("Publicando evento de donacion creada en RabbitMQ: {}", event);
    rabbitTemplate.convertAndSend(
        RabbitMQConfig.EXCHANGE_NAME,
        RabbitMQConfig.ROUTING_KEY_CREADA,
        event);
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonacionAsignada(DonacionAsignadaEvent event) {
    log.info("Publicando evento de donacion asignada en RabbitMQ: {}", event);
    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_NAME,
          RabbitMQConfig.ROUTING_KEY_ASIGNADA,
          event);
    } catch (Exception ex) {
      log.error(
          "No se pudo publicar donacion.asignada en donaciones.topic para donación {}",
          event.getDonacionId(),
          ex);
    }

    try {
      Map<String, Object> notificacion = new HashMap<>();
      notificacion.put("idUsuario", event.getDonanteId());
      notificacion.put("donanteId", event.getDonanteId());
      notificacion.put("entidad", event.getEntidadNombre());
      notificacion.put("entidadNombre", event.getEntidadNombre());
      notificacion.put("entidadBeneficiariaId", event.getEntidadBeneficiariaId());
      notificacion.put("entidadUsuarioId", event.getEntidadUsuarioId());
      notificacion.put("donacionId", event.getDonacionId());
      notificacion.put("descripcionDonacion", event.getDescripcionDonacion());
      notificacion.put("destino", event.getDestino());
      notificacion.put("latitud", event.getLatitud());
      notificacion.put("longitud", event.getLongitud());
      notificacion.put("pesoKg", event.getPesoKg());
      notificacion.put("volumenM3", event.getVolumenM3());
      notificacion.put("codigo", event.getCodigo());
      notificacion.put("bienes", event.getBienes());

      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_EVENTS_NAME,
          RabbitMQConfig.ROUTING_KEY_DONACION_ASIGNACION,
          notificacion);
    } catch (Exception ex) {
      log.error(
          "No se pudo publicar donacion.asignacion en eventos para donación {}",
          event.getDonacionId(),
          ex);
    }
  }

  @Async
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonanteInactivo(DonanteInactivoEvent event) {
    log.info("Publicando evento de donante inactivo en RabbitMQ: {}", event);
    rabbitTemplate.convertAndSend(
        RabbitMQConfig.EXCHANGE_NAME,
        RabbitMQConfig.ROUTING_KEY_INACTIVO,
        event);
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onCrearUsuario(CrearUsuarioEvent event) {
    log.debug("Publicando comando de crear usuario en RabbitMQ para email={}", event.email());
    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_AUTH_NAME,
          RabbitMQConfig.ROUTING_KEY_CREAR_USUARIO,
          event);
    } catch (Exception ex) {
      log.warn(
          "No se pudo publicar usuario.crear en auth.topic para {}: {}",
          event.email(),
          ex.getMessage());
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onNotificacionBienvenida(NotificacionBienvenidaEvent event) {
    log.debug("Publicando evento de bienvenida en RabbitMQ para usuario={}", event.idUsuario());

    Map<String, Object> req = new HashMap<>();
    req.put("idUsuario", event.idUsuario());
    req.put("tipo", "DONANTE");
    req.put("mensaje", event.mensaje());
    req.put("email", event.email());
    req.put("telefono", event.telefono());
    req.put("origenMasivo", event.origenMasivo());

    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_EVENTS_NAME,
          RabbitMQConfig.ROUTING_KEY_NUEVA_NOTIFICACION,
          req);
    } catch (Exception ex) {
      log.warn(
          "No se pudo publicar nueva.notificacion de bienvenida para usuario {}: {}",
          event.idUsuario(),
          ex.getMessage());
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonanteActualizado(DonanteActualizadoEvent event) {
    log.debug("Publicando donante.actualizado para donanteId={}", event.donanteId());
    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_NAME,
          RabbitMQConfig.ROUTING_KEY_DONANTE_ACTUALIZADO,
          event);
    } catch (Exception ex) {
      log.warn(
          "No se pudo publicar donante.actualizado para donante {}: {}",
          event.donanteId(),
          ex.getMessage());
    }
  }

  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  public void onDonanteContactoActualizado(DonanteContactoActualizadoEvent event) {
    log.debug("Publicando donante.contacto.actualizado para usuario={}", event.idUsuario());
    try {
      rabbitTemplate.convertAndSend(
          RabbitMQConfig.EXCHANGE_EVENTS_NAME,
          RabbitMQConfig.ROUTING_KEY_DONANTE_CONTACTO_ACTUALIZADO,
          event);
    } catch (Exception ex) {
      log.warn(
          "No se pudo publicar donante.contacto.actualizado para usuario {}: {}",
          event.idUsuario(),
          ex.getMessage());
    }
  }
}
