package com.donatrack.serviciodonaciones.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.config.RabbitMQConfig;
import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.donantes.Ubicacion;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.publishers.RabbitMQEventPublisher;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.EntidadBeneficiariaRepository;
import com.donatrack.serviciodonaciones.services.strategies.AsignarStrategy;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.ApplicationEventPublisher;

class AsignarStrategyAndPublisherTest {

  @Test
  @DisplayName("AsignarStrategy transiciona a ASIGNACION_REALIZADA y emite evento enriquecido")
  void asignarStrategy_EmiteEventoConEntidadUsuarioYDonante() {
    EntidadBeneficiariaRepository entidadRepo = mock(EntidadBeneficiariaRepository.class);
    DonacionEntranteRepository entranteRepo = mock(DonacionEntranteRepository.class);
    ApplicationEventPublisher springPublisher = mock(ApplicationEventPublisher.class);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        "Comedor Escobar Sonrisas",
        new Ubicacion(-34.35, -58.78, "Escobar", "Calle Asborno 840"));
    entidad.setId(1L);
    entidad.setUsuarioId(17L);

    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(3L, "Sillas tapizadas", null, "unidades", 10, sillas, false, false, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 2L);

    Donante donante = mock(Donante.class);
    when(donante.getId()).thenReturn(4L);
    DonacionEntrante entrante =
        new DonacionEntrante(donante, "Mobiliario de oficina", List.of(donacion), 2L);

    when(entidadRepo.findById(1L)).thenReturn(Optional.of(entidad));
    when(entranteRepo.findByDonacionSegmentadaId(2L)).thenReturn(Optional.of(entrante));

    AsignarStrategy strategy = new AsignarStrategy(entidadRepo, entranteRepo, springPublisher);
    strategy.ejecutar(donacion, new ComandoTransicionDto(ComandoTransicion.ASIGNAR, null, 1L, null));

    assertEquals(TipoEstadoDonacion.ASIGNACION_REALIZADA, donacion.getTipoEstado());

    ArgumentCaptor<DonacionAsignadaEvent> captor =
        ArgumentCaptor.forClass(DonacionAsignadaEvent.class);
    verify(springPublisher).publishEvent(captor.capture());
    DonacionAsignadaEvent evento = captor.getValue();
    assertEquals(2L, evento.getDonacionId());
    assertEquals(4L, evento.getDonanteId());
    assertEquals(1L, evento.getEntidadBeneficiariaId());
    assertEquals(17L, evento.getEntidadUsuarioId());
    assertEquals("Comedor Escobar Sonrisas", evento.getEntidadNombre());
    assertEquals("10 unidades de Sillas y Bancos", evento.getDescripcionDonacion());
    assertEquals("Calle Asborno 840, Escobar", evento.getDestino());
    assertEquals(1, evento.getBienes().size());
    assertEquals("ENT-002", evento.getCodigo());
    assertEquals(4L, evento.getIdUsuario());
    assertEquals("Comedor Escobar Sonrisas", evento.getEntidad());
  }

  @Test
  @DisplayName("AsignarStrategy no duplica el barrio cuando la dirección ya lo incluye")
  void asignarStrategy_NoDuplicaBarrioEnDestino() {
    EntidadBeneficiariaRepository entidadRepo = mock(EntidadBeneficiariaRepository.class);
    DonacionEntranteRepository entranteRepo = mock(DonacionEntranteRepository.class);
    ApplicationEventPublisher springPublisher = mock(ApplicationEventPublisher.class);

    EntidadBeneficiaria entidad = new EntidadBeneficiaria(
        "Centro Recreativo y Social Quilmes",
        new Ubicacion(-34.724, -58.256, "Quilmes", "Mitre 650, Quilmes"));
    entidad.setId(29L);
    entidad.setUsuarioId(31L);

    Subcategoria sillas = new Subcategoria("Sillas y Bancos", null, 30L);
    Bien bien = new Bien(4L, "Sillas usadas", null, "unidades", 6, sillas, false, false, null);
    DonacionSegmentada donacion =
        new DonacionSegmentada(LocalDate.now(), List.of(bien), sillas, 22L);

    when(entidadRepo.findById(29L)).thenReturn(Optional.of(entidad));
    when(entranteRepo.findByDonacionSegmentadaId(22L)).thenReturn(Optional.empty());

    AsignarStrategy strategy = new AsignarStrategy(entidadRepo, entranteRepo, springPublisher);
    strategy.ejecutar(donacion, new ComandoTransicionDto(ComandoTransicion.ASIGNAR, null, 29L, null));

    ArgumentCaptor<DonacionAsignadaEvent> captor =
        ArgumentCaptor.forClass(DonacionAsignadaEvent.class);
    verify(springPublisher).publishEvent(captor.capture());
    assertEquals("Mitre 650, Quilmes", captor.getValue().getDestino());
  }

  @Test
  @DisplayName("RabbitMQEventPublisher emite en donaciones.topic y en eventos y aisla errores")
  void publisher_EmiteEnAmbosExchangesYAislaFallos() {
    RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
    RabbitMQEventPublisher publisher = new RabbitMQEventPublisher(rabbitTemplate);

    DonacionAsignadaEvent event = new DonacionAsignadaEvent(
        2L,
        4L,
        1L,
        17L,
        "Comedor Escobar Sonrisas",
        "Sillas tapizadas",
        "Calle Asborno 840",
        -34.35,
        -58.78,
        15.0,
        0.5,
        List.of(new BienAsignadoPayload("Sillas", "unidades", 10)));

    publisher.onDonacionAsignada(event);

    verify(rabbitTemplate).convertAndSend(
        RabbitMQConfig.EXCHANGE_NAME,
        RabbitMQConfig.ROUTING_KEY_ASIGNADA,
        event);

    ArgumentCaptor<Map<String, Object>> notifCaptor = ArgumentCaptor.forClass(Map.class);
    verify(rabbitTemplate).convertAndSend(
        eq(RabbitMQConfig.EXCHANGE_EVENTS_NAME),
        eq(RabbitMQConfig.ROUTING_KEY_DONACION_ASIGNACION),
        notifCaptor.capture());

    Map<String, Object> payload = notifCaptor.getValue();
    assertEquals(4L, payload.get("idUsuario"));
    assertEquals(4L, payload.get("donanteId"));
    assertEquals(17L, payload.get("entidadUsuarioId"));
    assertEquals("Comedor Escobar Sonrisas", payload.get("entidad"));
    assertEquals("Comedor Escobar Sonrisas", payload.get("entidadNombre"));
    assertEquals(2L, payload.get("donacionId"));
    assertEquals("ENT-002", payload.get("codigo"));
    assertEquals("Calle Asborno 840", payload.get("destino"));
    assertEquals(15.0, payload.get("pesoKg"));

    RabbitTemplate failingTemplate = mock(RabbitTemplate.class);
    doThrow(new RuntimeException("Broker error"))
        .when(failingTemplate)
        .convertAndSend(
            eq(RabbitMQConfig.EXCHANGE_NAME),
            eq(RabbitMQConfig.ROUTING_KEY_ASIGNADA),
            any(Object.class));

    RabbitMQEventPublisher resilientPublisher = new RabbitMQEventPublisher(failingTemplate);
    resilientPublisher.onDonacionAsignada(event);
    verify(failingTemplate).convertAndSend(
        eq(RabbitMQConfig.EXCHANGE_EVENTS_NAME),
        eq(RabbitMQConfig.ROUTING_KEY_DONACION_ASIGNACION),
        any(Map.class));
  }
}
