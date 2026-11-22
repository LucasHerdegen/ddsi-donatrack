package com.donatrack.serviciologistica.clients;

import com.donatrack.serviciologistica.dtos.clients.NotificationRequest;
import com.donatrack.serviciologistica.dtos.clients.TipoUser;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificacionesClient {
  private final AmqpTemplate rabbitTemplate;
  private final EntregasRepository entregasRepository;

  @Value("${donatrack.events.exchange}")
  private String exchange;

  @Value("${donatrack.events.routing-keys.nueva-notificacion}")
  private String routingKey;

  public void notificarInicioTraslado(Long entregaId) {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String mensajeDonante = "Tu donación con destino " + entrega.getDestino() + " está en camino";
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "Tu entrega asignada está en camino";
    this.enviarNotificacion(
        entrega.getEntidadBeneficiariaId(), TipoUser.ENTIDAD_BENEFICIARIA, mensajeEntidad);
  }

  public void notificarFallaEntrega(Long entregaId) {
    notificarFallaEntrega(entregaId, null);
  }

  public void notificarFallaEntrega(Long entregaId, String motivo) {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String detalleMotivo =
        (motivo != null && !motivo.isBlank()) ? ". Motivo: " + motivo.trim() : "";
    String mensajeDonante = "Hubo un problema con la entrega de tu donación" + detalleMotivo;
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "No se pudo completar la entrega programada" + detalleMotivo;
    this.enviarNotificacion(
        entrega.getEntidadBeneficiariaId(), TipoUser.ENTIDAD_BENEFICIARIA, mensajeEntidad);
  }

  public void notificarConfirmacionEntrega(Long entregaId) {
    var entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String mensajeDonante = "Tu donación ha sido entregada con éxito";
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "La entrega ha sido confirmada";
    this.enviarNotificacion(
        entrega.getEntidadBeneficiariaId(), TipoUser.ENTIDAD_BENEFICIARIA, mensajeEntidad);
  }

  private void enviarNotificacion(Long idUsuario, TipoUser tipo, String mensaje) {
    var request = new NotificationRequest(idUsuario, tipo, mensaje);
    this.rabbitTemplate.convertAndSend(this.exchange, this.routingKey, request);
  }
}
