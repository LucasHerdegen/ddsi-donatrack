package com.donatrack.serviciodonaciones.events.listeners;

import com.donatrack.serviciodonaciones.config.RabbitMQConfig;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.UsuarioRegistradoEvent;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.DonanteService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RabbitMQEventListener
{
  private final DonacionService donacionService;
  private final DonanteService donanteService;

  @RabbitListener(
      queues = RabbitMQConfig.QUEUE_USUARIO_REGISTRADO,
      concurrency = "${donatrack.rabbitmq.usuario-registrado.concurrency:4-6}")
  public void onUsuarioRegistrado(UsuarioRegistradoEvent event) {
    log.debug("Evento usuario registrado recibido: id={}, rol={}", event.id(), event.rol());
    if ("DONANTE".equalsIgnoreCase(event.rol())) {
      try {
        donanteService.finalizarCreacionDonante(event);
      } catch (Exception e) {
        log.warn("No se pudo crear el donante para el usuario {}: {}", event.id(), e.getMessage());
      }
    }
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_PLANIFICADA)
  public void onDonacionPlanificada(Map<String, Object> event)
  {
    log.info("Evento donacion planificada recibido: {}", event);
    Long donacionId = getDonacionId(event);
    if (donacionId != null)
    {
      try
      {
        ComandoTransicionDto cmd = new ComandoTransicionDto(
            ComandoTransicion.PREPARAR, "Planificada por logistica", null, null);
        donacionService.changeDonacionState(donacionId, cmd);
      }
      catch (InvalidTransitionException e)
      {
        log.warn("Transición ignorada al procesar donacion.planificada para {}: {}",
            donacionId, e.getMessage());
      }
      catch (Exception e)
      {
        log.error("Error al procesar donacion.planificada para {}: {}",
            donacionId, e.getMessage(), e);
      }
    }
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_EN_TRASLADO)
  public void onDonacionEnTraslado(Map<String, Object> event)
  {
    log.info("Evento donacion en traslado recibido: {}", event);
    Long donacionId = getDonacionId(event);
    if (donacionId != null)
    {
      try
      {
        ComandoTransicionDto cmd = new ComandoTransicionDto(
            ComandoTransicion.DESPACHAR, "En traslado por logistica", null, null);
        donacionService.changeDonacionState(donacionId, cmd);
      }
      catch (InvalidTransitionException e)
      {
        log.warn("Transición ignorada al procesar donacion.en_traslado para {}: {}",
            donacionId, e.getMessage());
      }
      catch (Exception e)
      {
        log.error("Error al procesar donacion.en_traslado para {}: {}",
            donacionId, e.getMessage(), e);
      }
    }
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_ENTREGADA)
  public void onDonacionEntregada(Map<String, Object> event)
  {
    log.info("Evento donacion entregada recibido: {}", event);
    Long donacionId = getDonacionId(event);
    if (donacionId != null)
    {
      try
      {
        List<String> fotos = null;
        if (event.containsKey("fotos") && event.get("fotos") instanceof List<?> rawFotos)
        {
          fotos = rawFotos.stream().map(Object::toString).toList();
        }

        ComandoTransicionDto cmd = new ComandoTransicionDto(
            ComandoTransicion.ENTREGAR, "Entregada por logistica", null, fotos);

        donacionService.changeDonacionState(donacionId, cmd);
      }
      catch (InvalidTransitionException e)
      {
        log.warn("Transición ignorada al procesar donacion.entregada para {}: {}",
            donacionId, e.getMessage());
      }
      catch (Exception e)
      {
        log.error("Error al procesar donacion.entregada para {}: {}",
            donacionId, e.getMessage(), e);
      }
    }
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_FALLIDA)
  public void onDonacionFallida(Map<String, Object> event)
  {
    log.info("Evento donacion fallida recibido: {}", event);
    Long donacionId = getDonacionId(event);
    String justificacion = event.containsKey("motivo")
        ? event.get("motivo").toString() : "Falla en logistica";
    if (donacionId != null)
    {
      try
      {
        ComandoTransicionDto cmd = new ComandoTransicionDto(
            ComandoTransicion.FALLAR, justificacion, null, null);
        donacionService.changeDonacionState(donacionId, cmd);
      }
      catch (InvalidTransitionException e)
      {
        log.warn("Transición ignorada al procesar donacion.fallida para {}: {}",
            donacionId, e.getMessage());
      }
      catch (Exception e)
      {
        log.error("Error al procesar donacion.fallida para {}: {}",
            donacionId, e.getMessage(), e);
      }
    }
  }

  @RabbitListener(queues = RabbitMQConfig.QUEUE_DEVUELTA)
  public void onDonacionDevuelta(Map<String, Object> event)
  {
    log.info("Evento donacion devuelta recibido: {}", event);
    Long donacionId = getDonacionId(event);
    if (donacionId != null)
    {
      try
      {
        ComandoTransicionDto cmd = new ComandoTransicionDto(
            ComandoTransicion.DEVOLVER, "Devuelta al deposito", null, null);

        donacionService.changeDonacionState(donacionId, cmd);
      }
      catch (InvalidTransitionException e)
      {
        log.warn("Transición ignorada al procesar donacion.devuelta para {}: {}",
            donacionId, e.getMessage());
      }
      catch (Exception e)
      {
        log.error("Error al procesar donacion.devuelta para {}: {}",
            donacionId, e.getMessage(), e);
      }
    }
  }

  private Long getDonacionId(Map<String, Object> event)
  {
    if (event == null || !event.containsKey("donacionId"))
      return null;

    Object idObj = event.get("donacionId");

    if (idObj instanceof Number)
      return ((Number) idObj).longValue();
    else if (idObj instanceof String)
      return Long.valueOf((String) idObj);

    return null;
  }
}
