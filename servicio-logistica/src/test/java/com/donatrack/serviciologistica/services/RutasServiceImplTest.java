package com.donatrack.serviciologistica.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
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
import java.time.LocalDate;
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

  @Test
  @DisplayName("Deduplicación: Omite entrega ya asignada a ruta activa y no guarda ruta vacía")
  void gestionarRutasExitosasOmiteEntregaYaAsignadaAOtraRutaActiva() {
    String patenteCamion1 = "AB 123 CD";
    String patenteCamion2 = "EF 456 GH";
    Camion camion1 = new Camion(
        new ObjectId("6520a0000000000000000001"), 20.0, 3.0, 5000.0, patenteCamion1);
    Camion camion2 = new Camion(
        new ObjectId("6520a0000000000000000002"), 15.0, 2.8, 3500.0, patenteCamion2);

    Entrega entrega4 = new Entrega(
        4L, 14L, List.of(), "Escobar", -34.35, -58.78, 40.0, 0.8, 17L);
    entrega4.setCodigo("ENT-004-ESCOBAR");

    EntregaDiaria rutaPrevia = new EntregaDiaria(
        LocalDate.now(),
        camion2,
        List.of(new Parada(1, entrega4, OffsetDateTime.now().plusHours(1))),
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(2),
        120,
        30.0);

    when(entregasRepository.getEntregasDiarias()).thenReturn(List.of(rutaPrevia));
    when(camionRepository.getCamionPorPatente(patenteCamion1)).thenReturn(camion1);
    when(entregasRepository.getEntregaPorCodigo("ENT-004-ESCOBAR")).thenReturn(entrega4);

    ParadaDto parada = new ParadaDto(1, "ENT-004-ESCOBAR", OffsetDateTime.now().plusHours(1));
    RutaDto rutaDuplicada = new RutaDto(
        patenteCamion1,
        "ROUTE-DUP",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(2),
        20.0,
        90,
        List.of(parada));

    RequestWebhookSuccess request = new RequestWebhookSuccess();
    ReflectionTestUtils.setField(request, "requestId", "req-dup-1");
    ReflectionTestUtils.setField(request, "data", new RequestData(List.of(rutaDuplicada), List.of()));

    rutasService.gestionarRutasExitosas(request);

    verify(entregasRepository, never()).guardarEntregaDiaria(any());
    verify(publicadorService, never()).publicarDonacionPlanificada(any());
  }

  @Test
  @DisplayName("Deduplicación: Mantiene entregas nuevas para camiones con rutas y evita repetir paradas")
  void gestionarRutasExitosasConservaEntregasNuevasYOmiteDuplicadasEnMismoWebhook() {
    Camion camion1 = new Camion(
        new ObjectId("6520a0000000000000000001"), 20.0, 3.0, 5000.0, "AB 123 CD");
    Camion camion2 = new Camion(
        new ObjectId("6520a0000000000000000002"), 15.0, 2.8, 3500.0, "EF 456 GH");

    Entrega entrega4 = new Entrega(
        4L, 14L, List.of(), "Escobar", -34.35, -58.78, 40.0, 0.8, 17L);
    Entrega entrega21 = new Entrega(
        21L, 15L, List.of(), "Luján", -34.57, -59.10, 25.0, 0.5, 18L);

    when(entregasRepository.getEntregasDiarias()).thenReturn(List.of());
    when(camionRepository.getCamionPorPatente("AB 123 CD")).thenReturn(camion1);
    when(camionRepository.getCamionPorPatente("EF 456 GH")).thenReturn(camion2);
    when(entregasRepository.getEntrega(4L)).thenReturn(entrega4);
    when(entregasRepository.getEntrega(21L)).thenReturn(entrega21);

    RutaDto ruta1 = new RutaDto(
        "AB 123 CD",
        "R-1",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(2),
        15.0,
        60,
        List.of(new ParadaDto(1, "4", OffsetDateTime.now().plusHours(1))));
    RutaDto ruta2 = new RutaDto(
        "EF 456 GH",
        "R-2",
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(3),
        30.0,
        120,
        List.of(
            new ParadaDto(1, "4", OffsetDateTime.now().plusHours(1)),
            new ParadaDto(2, "21", OffsetDateTime.now().plusHours(2))));

    RequestWebhookSuccess request = new RequestWebhookSuccess();
    ReflectionTestUtils.setField(request, "requestId", "req-mix-1");
    ReflectionTestUtils.setField(request, "data", new RequestData(List.of(ruta1, ruta2), List.of()));

    rutasService.gestionarRutasExitosas(request);

    ArgumentCaptor<EntregaDiaria> captor = ArgumentCaptor.forClass(EntregaDiaria.class);
    verify(entregasRepository, times(2)).guardarEntregaDiaria(captor.capture());

    List<EntregaDiaria> guardadas = captor.getAllValues();
    assertThat(guardadas.get(0).getParadas()).extracting(p -> p.getEntrega().getId())
        .containsExactly(4L);
    assertThat(guardadas.get(1).getParadas()).extracting(p -> p.getEntrega().getId())
        .containsExactly(21L);
    verify(publicadorService).publicarDonacionPlanificada(4L);
    verify(publicadorService).publicarDonacionPlanificada(21L);
  }
}
