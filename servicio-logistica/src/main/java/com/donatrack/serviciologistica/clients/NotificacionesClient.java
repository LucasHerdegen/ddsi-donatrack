package com.donatrack.serviciologistica.clients;

import com.donatrack.serviciologistica.domain.entregas.Bien;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.dtos.clients.NotificationRequest;
import com.donatrack.serviciologistica.dtos.clients.TipoUser;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionesClient {

  private static final DateTimeFormatter FORMATO_FECHA =
      DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private final AmqpTemplate rabbitTemplate;
  private final EntregasRepository entregasRepository;

  @Value("${donatrack.events.exchange}")
  private String exchange;

  @Value("${donatrack.events.routing-keys.nueva-notificacion}")
  private String routingKey;

  public void notificarInicioTraslado(Long entregaId) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String mensajeDonante = "Tu donación con destino " + entrega.getDestino() + " está en camino";
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "Tu entrega asignada está en camino";
    this.enviarNotificacion(
        resolverUsuarioEntidad(entrega),
        TipoUser.ENTIDAD_BENEFICIARIA,
        mensajeEntidad);
  }

  public void notificarFallaEntrega(Long entregaId) {
    notificarFallaEntrega(entregaId, null);
  }

  public void notificarFallaEntrega(Long entregaId, String motivo) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String referenciaDonacion = "#" + entrega.getId();
    String detalleDestino = (entrega.getDestino() != null && !entrega.getDestino().isBlank())
        ? " hacia " + entrega.getDestino().trim()
        : "";
    String detalleMotivo = (motivo != null && !motivo.isBlank())
        ? " Motivo: " + motivo.trim() + "."
        : "";

    String mensajeDonante = "No se pudo completar la entrega de tu donación "
        + referenciaDonacion
        + detalleDestino
        + "."
        + detalleMotivo
        + " Quedó señalada para regresar al depósito y ser replanificada.";
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "No se pudo completar la entrega programada de la donación "
        + referenciaDonacion
        + detalleDestino
        + "."
        + detalleMotivo
        + " Regresará al depósito para coordinar su replanificación.";
    this.enviarNotificacion(
        resolverUsuarioEntidad(entrega),
        TipoUser.ENTIDAD_BENEFICIARIA,
        mensajeEntidad);

    String mensajeAdmin = "Incidente en entrega de donación "
        + referenciaDonacion
        + detalleDestino
        + "."
        + detalleMotivo
        + " Quedó señalada para regresar al depósito y ser replanificada.";
    this.enviarNotificacion(null, TipoUser.ADMIN, mensajeAdmin);
  }

  public void notificarConfirmacionEntrega(Long entregaId) {
    Entrega entrega = this.entregasRepository.getEntrega(entregaId);

    if (entrega == null) {
      return;
    }

    String detalleDestino = (entrega.getDestino() != null && !entrega.getDestino().isBlank())
        ? " con destino " + entrega.getDestino().trim()
        : "";
    String detalleEntrega = construirDetalleEntregaDonante(entrega);
    String mensajeDonante = "¡Muchas gracias por tu aporte solidario! Tu donación #"
        + entrega.getId()
        + detalleDestino
        + " fue entregada con éxito"
        + detalleEntrega
        + ". Ya podés ver el comprobante fotográfico en Mis Donaciones.";
    this.enviarNotificacion(entrega.getDonanteId(), TipoUser.DONANTE, mensajeDonante);

    String mensajeEntidad = "La recepción de la donación #" + entrega.getId()
        + " fue confirmada correctamente.";
    this.enviarNotificacion(
        resolverUsuarioEntidad(entrega),
        TipoUser.ENTIDAD_BENEFICIARIA,
        mensajeEntidad);
  }

  private String construirDetalleEntregaDonante(Entrega entrega) {
    StringBuilder detalle = new StringBuilder();
    List<Bien> bienes = entrega.getBienes();
    if (bienes != null && !bienes.isEmpty()) {
      String resumenBienes = bienes.stream()
          .filter(Objects::nonNull)
          .map(this::formatearBien)
          .filter(texto -> !texto.isBlank())
          .collect(Collectors.joining(", "));
      if (!resumenBienes.isBlank()) {
        detalle.append(" (").append(resumenBienes).append(')');
      }
    }
    if (entrega.getFechaEntregada() != null) {
      detalle.append(" el ").append(entrega.getFechaEntregada().format(FORMATO_FECHA));
    }
    return detalle.toString();
  }

  private String formatearBien(Bien bien) {
    String descripcion = bien.getDescripcion() != null ? bien.getDescripcion().trim() : "";
    if (descripcion.isBlank()) {
      return "";
    }
    if (bien.getCantidad() > 0) {
      String magnitud = bien.getMagnitud() != null && !bien.getMagnitud().isBlank()
          ? " " + bien.getMagnitud().trim()
          : "";
      return bien.getCantidad() + magnitud + " de " + descripcion;
    }
    return descripcion;
  }

  private Long resolverUsuarioEntidad(Entrega entrega) {
    return entrega.getEntidadUsuarioIdEfectivo();
  }

  private void enviarNotificacion(Long idUsuario, TipoUser tipo, String mensaje) {
    if (idUsuario == null && tipo != TipoUser.ADMIN) {
      log.warn("Omitiendo notificación {} sin usuario destinatario: {}", tipo, mensaje);
      return;
    }
    NotificationRequest request = new NotificationRequest(idUsuario, tipo, mensaje);
    this.rabbitTemplate.convertAndSend(this.exchange, this.routingKey, request);
  }
}
