package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.ParadaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDto;
import com.donatrack.serviciologistica.dtos.webhook.RequestData;
import com.donatrack.serviciologistica.dtos.webhook.RequestError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.implem.PublicadorService;
import com.donatrack.serviciologistica.services.implem.RutasServiceImpl;
import java.time.OffsetDateTime;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class RutasServiceImplTest {

  @Mock
  private EntregasRepository entregasRepository;

  @Mock
  private CamionRepository camionRepository;

  @Mock
  private EstadoRutasService estadoRutasService;

  @Mock
  private PublicadorService publicadorService;

  private RutasServiceImpl rutasService;

  @BeforeEach
  void setUp() {
    rutasService = new RutasServiceImpl(
        entregasRepository,
        camionRepository,
        estadoRutasService,
        publicadorService
    );
  }

  @Test
  @DisplayName("Happy Path: Procesa rutas exitosas resolviendo camion por patente y entrega por codigo comercial")
  void gestionarRutasExitosasConPatenteYCodigo() {
    String patente = "AB 123 CD";
    String codigoEntrega = "ENT-004-ESCOBAR";
    ObjectId camionId = new ObjectId("6520a0000000000000000001");
    Camion camion = new Camion(camionId, 20.0, 3.0, 5000.0, patente);

    Entrega entrega = new Entrega(4L, 14L, List.of(), "Belén de Escobar", -34.35, -58.78, 40.0, 0.8, 17L);
    entrega.setCodigo(codigoEntrega);

    when(camionRepository.getCamionPorPatente(patente)).thenReturn(camion);
    when(entregasRepository.getEntregaPorCodigo(codigoEntrega)).thenReturn(entrega);

    ParadaDto parada = new ParadaDto(1, codigoEntrega, OffsetDateTime.now().plusHours(1));
    RutaDto ruta = new RutaDto(
        patente,
        "ROUTE-001",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(3),
        25.5,
        180,
        List.of(parada)
    );

    RequestData data = new RequestData(List.of(ruta), List.of());
    RequestWebhookSuccess request = new RequestWebhookSuccess();
    ReflectionTestUtils.setField(request, "requestId", "req-test-1");
    ReflectionTestUtils.setField(request, "data", data);

    rutasService.gestionarRutasExitosas(request);

    verify(estadoRutasService).actualizarEstado("req-test-1", "COMPLETED");
    verify(publicadorService).publicarDonacionPlanificada(4L);

    ArgumentCaptor<EntregaDiaria> captor = ArgumentCaptor.forClass(EntregaDiaria.class);
    verify(entregasRepository).guardarEntregaDiaria(captor.capture());

    EntregaDiaria guardada = captor.getValue();
    assertThat(guardada.getCamion().getPatente()).isEqualTo(patente);
    assertThat(guardada.getDistancia()).isEqualTo(25.5);
    assertThat(guardada.getParadas()).hasSize(1);
    assertThat(guardada.getParadas().get(0).getEntrega().getId()).isEqualTo(4L);
  }

  @Test
  @DisplayName("Happy Path: Procesa rutas resolviendo camion por ObjectId y entrega por ID numerico")
  void gestionarRutasExitosasConObjectIdYIdNumerico() {
    ObjectId camionId = new ObjectId("6520a0000000000000000002");
    Camion camion = new Camion(camionId, 15.0, 2.8, 3500.0, "EF 456 GH");
    Entrega entrega = new Entrega(11L, 3L, List.of(), "Escobar", -34.35, -58.78, 30.0, 0.6, 17L);

    when(camionRepository.getCamionPorId(camionId)).thenReturn(camion);
    when(entregasRepository.getEntrega(11L)).thenReturn(entrega);

    ParadaDto parada = new ParadaDto(1, "11", OffsetDateTime.now().plusHours(2));
    RutaDto ruta = new RutaDto(
        camionId.toHexString(),
        "ROUTE-002",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(4),
        42.0,
        240,
        List.of(parada)
    );

    RequestData data = new RequestData(List.of(ruta), List.of());
    RequestWebhookSuccess request = new RequestWebhookSuccess();
    ReflectionTestUtils.setField(request, "requestId", "req-test-2");
    ReflectionTestUtils.setField(request, "data", data);

    rutasService.gestionarRutasExitosas(request);

    verify(estadoRutasService).actualizarEstado("req-test-2", "COMPLETED");
    verify(publicadorService).publicarDonacionPlanificada(11L);
    verify(entregasRepository).guardarEntregaDiaria(any(EntregaDiaria.class));
  }

  @Test
  @DisplayName("Failing Path: gestionarRutasErroneas actualiza estado a FAILED")
  void gestionarRutasErroneasActualizaEstado() {
    RequestWebhookError request = new RequestWebhookError();
    ReflectionTestUtils.setField(request, "requestId", "req-fallido-1");
    RequestError error = new RequestError();
    ReflectionTestUtils.setField(error, "code", "UNPROCESSABLE_ROUTE");
    ReflectionTestUtils.setField(error, "message", "Error matemático");
    ReflectionTestUtils.setField(request, "error", error);

    rutasService.gestionarRutasErroneas(request);

    verify(estadoRutasService).actualizarEstado("req-fallido-1", "FAILED");
    verify(entregasRepository, never()).guardarEntregaDiaria(any());
  }

  @Test
  @DisplayName("Failing Path: Si el camión no existe omite la ruta sin lanzar excepción")
  void gestionarRutasExitosasCamionInexistenteOmiteRuta() {
    RutaDto ruta = new RutaDto(
        "PATENTE_INEXISTENTE",
        "ROUTE-003",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(1),
        10.0,
        60,
        List.of()
    );

    when(camionRepository.getCamionPorPatente("PATENTE_INEXISTENTE")).thenReturn(null);

    RequestData data = new RequestData(List.of(ruta), List.of());
    RequestWebhookSuccess request = new RequestWebhookSuccess();
    ReflectionTestUtils.setField(request, "requestId", "req-test-3");
    ReflectionTestUtils.setField(request, "data", data);

    rutasService.gestionarRutasExitosas(request);

    verify(estadoRutasService).actualizarEstado("req-test-3", "COMPLETED");
    verify(entregasRepository, never()).guardarEntregaDiaria(any());
  }
}
