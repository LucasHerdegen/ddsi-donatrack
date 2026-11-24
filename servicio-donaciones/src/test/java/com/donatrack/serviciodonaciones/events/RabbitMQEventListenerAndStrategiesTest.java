package com.donatrack.serviciodonaciones.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciodonaciones.domain.donaciones.Bien;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionEntrante;
import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.donantes.Donante;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import com.donatrack.serviciodonaciones.events.listeners.RabbitMQEventListener;
import com.donatrack.serviciodonaciones.exceptions.InvalidTransitionException;
import com.donatrack.serviciodonaciones.repositories.DonacionEntranteRepository;
import com.donatrack.serviciodonaciones.repositories.NecesidadMaterialRepository;
import com.donatrack.serviciodonaciones.services.DonacionService;
import com.donatrack.serviciodonaciones.services.DonanteService;
import com.donatrack.serviciodonaciones.services.strategies.DespacharStrategy;
import com.donatrack.serviciodonaciones.services.strategies.DevolverStrategy;
import com.donatrack.serviciodonaciones.services.strategies.EntregarStrategy;
import com.donatrack.serviciodonaciones.services.strategies.PrepararStrategy;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class RabbitMQEventListenerAndStrategiesTest {

  @Test
  @DisplayName("PrepararStrategy es idempotente cuando la donacion ya esta LISTA_PARA_ENTREGAR")
  void prepararStrategy_Idempotente_NoLanzaExcepcion() {
    PrepararStrategy strategy = new PrepararStrategy();
    Subcategoria cat = new Subcategoria("Alimentos", null, 10L);
    DonacionSegmentada donacion = new DonacionSegmentada(
        LocalDate.now(), List.of(), cat, 4L);
    donacion.setTipoEstado(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);

    ComandoTransicionDto cmd = new ComandoTransicionDto(
        ComandoTransicion.PREPARAR, "Planificada", null, null);

    assertThatCode(() -> strategy.ejecutar(donacion, cmd)).doesNotThrowAnyException();
    assertThat(donacion.getTipoEstado()).isEqualTo(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
  }

  @Test
  @DisplayName("PrepararStrategy transiciona correctamente desde ASIGNACION_REALIZADA")
  void prepararStrategy_DesdeAsignacionRealizada_PasaAListaParaEntregar() {
    PrepararStrategy strategy = new PrepararStrategy();
    Subcategoria cat = new Subcategoria("Alimentos", null, 10L);
    DonacionSegmentada donacion = new DonacionSegmentada(
        LocalDate.now(), List.of(), cat, 4L);
    donacion.setTipoEstado(TipoEstadoDonacion.ASIGNACION_REALIZADA);

    ComandoTransicionDto cmd = new ComandoTransicionDto(
        ComandoTransicion.PREPARAR, "Planificada", null, null);

    strategy.ejecutar(donacion, cmd);
    assertThat(donacion.getTipoEstado()).isEqualTo(TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
  }

  @Test
  @DisplayName("DespacharStrategy es idempotente cuando la donacion ya esta EN_TRASLADO")
  void despacharStrategy_Idempotente_NoLanzaExcepcion() {
    DespacharStrategy strategy = new DespacharStrategy();
    Subcategoria cat = new Subcategoria("Alimentos", null, 10L);
    DonacionSegmentada donacion = new DonacionSegmentada(
        LocalDate.now(), List.of(), cat, 5L);
    donacion.setTipoEstado(TipoEstadoDonacion.EN_TRASLADO);

    ComandoTransicionDto cmd = new ComandoTransicionDto(
        ComandoTransicion.DESPACHAR, "En viaje", null, null);

    assertThatCode(() -> strategy.ejecutar(donacion, cmd)).doesNotThrowAnyException();
    assertThat(donacion.getTipoEstado()).isEqualTo(TipoEstadoDonacion.EN_TRASLADO);
  }

  @Test
  @DisplayName("EntregarStrategy es idempotente cuando la donacion ya esta ENTREGADA")
  void entregarStrategy_Idempotente_NoReemiteEvento() {
    ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
    DonacionEntranteRepository entranteRepo = mock(DonacionEntranteRepository.class);
    EntregarStrategy strategy = new EntregarStrategy(publisher, entranteRepo);

    Subcategoria cat = new Subcategoria("Alimentos", null, 10L);
    DonacionSegmentada donacion = new DonacionSegmentada(
        LocalDate.now(), List.of(), cat, 6L);
    donacion.setTipoEstado(TipoEstadoDonacion.ENTREGADA);

    ComandoTransicionDto cmd = new ComandoTransicionDto(
        ComandoTransicion.ENTREGAR, "Entregada", null, List.of("foto1.jpg"));

    assertThatCode(() -> strategy.ejecutar(donacion, cmd)).doesNotThrowAnyException();
    verify(publisher, never()).publishEvent(any());
  }

  @Test
  @DisplayName("RabbitMQEventListener.onDonacionPlanificada maneja InvalidTransition sin fallar")
  void onDonacionPlanificada_ConInvalidTransition_NoLanzaExcepcion() {
    DonacionService donacionService = mock(DonacionService.class);
    DonanteService donanteService = mock(DonanteService.class);
    RabbitMQEventListener listener = new RabbitMQEventListener(donacionService, donanteService);

    doThrow(new InvalidTransitionException("Cannot transit from LISTA_PARA_ENTREGAR"))
        .when(donacionService).changeDonacionState(eq(4L), any(ComandoTransicionDto.class));

    Map<String, Object> payload = Map.of("donacionId", 4L);

    assertThatCode(() -> listener.onDonacionPlanificada(payload)).doesNotThrowAnyException();
    verify(donacionService).changeDonacionState(eq(4L), any(ComandoTransicionDto.class));
  }

  @Test
  @DisplayName("EntregarStrategy acredita cobertura en la necesidad y publica evento")
  void entregarStrategy_AcreditaCoberturaNecesidadAlEntregar() {
    ApplicationEventPublisher publisher = mock(ApplicationEventPublisher.class);
    DonacionEntranteRepository entranteRepo = mock(DonacionEntranteRepository.class);
    NecesidadMaterialRepository necesidadRepo = mock(NecesidadMaterialRepository.class);
    EntregarStrategy strategy = new EntregarStrategy(publisher, entranteRepo, necesidadRepo);

    Subcategoria cat = new Subcategoria("Mobiliario", null, 30L);
    Bien bien = new Bien(1L, "Sillas", null, "unidades", 15, cat, false, true, null);
    DonacionSegmentada donacion = new DonacionSegmentada(
        LocalDate.now(), List.of(bien), cat, 13L);
    donacion.setTipoEstado(TipoEstadoDonacion.EN_TRASLADO);
    EntidadBeneficiaria entidad = new EntidadBeneficiaria();
    entidad.setId(18L);
    donacion.setEntidadBeneficiaria(entidad);

    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setId(1L);
    necesidad.setEsRecurrente(false);
    necesidad.setCantidadSolicitada(30);
    necesidad.setCantidadRecibida(15);
    donacion.setNecesidadMaterial(necesidad);

    when(entranteRepo.findByDonacionSegmentadaId(13L)).thenReturn(Optional.empty());

    strategy.ejecutar(donacion, new ComandoTransicionDto(
        ComandoTransicion.ENTREGAR, null, null, List.of("foto1.png")));

    assertThat(donacion.getTipoEstado()).isEqualTo(TipoEstadoDonacion.ENTREGADA);
    assertThat(necesidad.getCantidadRecibida()).isEqualTo(30);
    assertThat(necesidad.estaCerrada()).isTrue();
    verify(necesidadRepo).save(necesidad);
    verify(publisher).publishEvent(any(DonacionEntregadaEvent.class));
  }

  @Test
  @DisplayName("DevolverStrategy limpia vínculo con necesidad sin alterar cantidadRecibida")
  void devolverStrategy_NoDescuentaCantidadRecibida() {
    DevolverStrategy strategy = new DevolverStrategy();
    Subcategoria cat = new Subcategoria("Alimentos", null, 10L);
    Bien bien = new Bien(1L, "Fideos", null, "paquetes", 20, cat, false, true, null);
    DonacionSegmentada donacion = new DonacionSegmentada(LocalDate.now(), List.of(bien), cat, 10L);
    donacion.setTipoEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);

    NecesidadMaterial necesidad = new NecesidadMaterial();
    necesidad.setId(4L);
    necesidad.setCantidadSolicitada(100);
    necesidad.setCantidadRecibida(60);
    donacion.setNecesidadMaterial(necesidad);

    strategy.ejecutar(
        donacion,
        new ComandoTransicionDto(ComandoTransicion.DEVOLVER, null, null, null));

    assertThat(donacion.getTipoEstado()).isEqualTo(TipoEstadoDonacion.EN_DEPOSITO);
    assertThat(donacion.getNecesidadMaterial()).isNull();
    assertThat(necesidad.getCantidadRecibida()).isEqualTo(60);
  }

  @Test
  @DisplayName("RabbitMQEventListener.onDonacionEnTraslado procesa exitosamente")
  void onDonacionEnTraslado_Exitoso() {
    DonacionService donacionService = mock(DonacionService.class);
    DonanteService donanteService = mock(DonanteService.class);
    RabbitMQEventListener listener = new RabbitMQEventListener(donacionService, donanteService);

    Map<String, Object> payload = Map.of("donacionId", 5L);

    listener.onDonacionEnTraslado(payload);
    verify(donacionService).changeDonacionState(eq(5L), any(ComandoTransicionDto.class));
  }
}
