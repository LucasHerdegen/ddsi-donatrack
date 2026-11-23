package com.donatrack.serviciologistica.services.implem;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@SuppressFBWarnings({"EI_EXPOSE_REP", "EI_EXPOSE_REP2"})
public class PublicadorService {

  private final String exchange;
  private final RabbitTemplate rabbitTemplate;

  public PublicadorService(
      RabbitTemplate rabbitTemplate,
      @Value("${donatrack.donaciones.events.exchange}") String exchange) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
  }

  public void publicarDonacionPlanificada(Long donacionId) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", donacionId);

    this.rabbitTemplate.convertAndSend(exchange, "donacion.planificada", payload);
  }

  public void publicarDonacionEnTraslado(Long donacionId) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", donacionId);

    this.rabbitTemplate.convertAndSend(exchange, "donacion.en_traslado", payload);
  }

  public void publicarDonacionEntregada(Long donacionId) {
    publicarDonacionEntregada(donacionId, null, null, 0, null, List.of());
  }

  public void publicarDonacionEntregada(
      Long donacionId,
      Long donanteId,
      Long entidadBeneficiariaId,
      int cantidadItems,
      LocalDate fecha,
      List<String> fotos) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", donacionId);
    if (donanteId != null) {
      payload.put("donanteId", donanteId);
    }
    if (entidadBeneficiariaId != null) {
      payload.put("entidadBeneficiariaId", entidadBeneficiariaId);
    }
    if (cantidadItems > 0) {
      payload.put("cantidadItems", cantidadItems);
    }
    if (fecha != null) {
      payload.put("fecha", fecha.toString());
    }
    if (fotos != null && !fotos.isEmpty()) {
      payload.put("fotos", List.copyOf(fotos));
    }

    this.rabbitTemplate.convertAndSend(exchange, "donacion.entregada", payload);
  }

  public void publicarDonacionFallida(Long donacionId) {
    publicarDonacionFallida(donacionId, null);
  }

  public void publicarDonacionFallida(Long donacionId, String motivo) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", donacionId);
    if (motivo != null && !motivo.isBlank()) {
      payload.put("motivo", motivo.trim());
    }

    this.rabbitTemplate.convertAndSend(exchange, "donacion.fallida", payload);
  }

  public void publicarDonacionEnDeposito(Long donacionId) {
    Map<String, Object> payload = new HashMap<>();
    payload.put("donacionId", donacionId);

    this.rabbitTemplate.convertAndSend(exchange, "donacion.vuelta_deposito", payload);
  }
}
