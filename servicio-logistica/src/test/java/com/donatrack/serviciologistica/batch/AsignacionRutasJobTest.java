package com.donatrack.serviciologistica.batch;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.donatrack.serviciologistica.clients.RoutingApiClient;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteResponse;
import com.donatrack.serviciologistica.mappers.RoutingRequestMapper;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EstadoRutasService;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsignacionRutasJobTest {

  @Mock
  private EntregasRepository entregasRepo;
  @Mock
  private CamionRepository camionRepo;
  @Mock
  private RoutingRequestMapper requestMapper;
  @Mock
  private RoutingApiClient routingApiClient;
  @Mock
  private EstadoRutasService estadoRutasService;

  private AsignacionRutasJob job;

  @BeforeEach
  void setUp() {
    job = new AsignacionRutasJob(
        entregasRepo, camionRepo, requestMapper, routingApiClient, estadoRutasService
    );
  }

  @Test
  void ejecutar_SinEntregasPendientes_DevuelveNullYNoLlamaApi() {
    when(entregasRepo.getEntregas(any())).thenReturn(new ArrayList<>());
    when(camionRepo.getCamionesDisponibles()).thenReturn(crearCamiones(5));

    BatchJobResult result = job.ejecutar();

    assertNull(result);
    verify(routingApiClient, never()).solicitarPlanificacion(any());
  }

  @Test
  void ejecutar_ConMenosDe100Entregas_EnviaUnSoloLote() {
    List<Entrega> entregas = crearEntregas(50);
    List<Camion> camiones = crearCamiones(2);

    when(entregasRepo.getEntregas(any())).thenReturn(entregas);
    when(camionRepo.getCamionesDisponibles()).thenReturn(camiones);

    PlanRouteRequest mockRequest = mock(PlanRouteRequest.class);
    when(requestMapper.crearRequest(anyString(), eq(entregas), eq(camiones))).thenReturn(mockRequest);
    when(routingApiClient.solicitarPlanificacion(mockRequest))
        .thenReturn(new PlanRouteResponse("req-id-unico", "PENDING"));

    BatchJobResult result = job.ejecutar();

    assertNotNull(result);
    assertTrue(result.exitoso());

    verify(routingApiClient, times(1)).solicitarPlanificacion(mockRequest);
    verify(estadoRutasService, times(1))
        .registrarSolicitud(anyString(), eq("PENDING"), anyList());
  }

  @Test
  void ejecutar_ConMasDe100Entregas_DivideEnVariosLotes() {
    List<Entrega> entregas = crearEntregas(150);
    List<Camion> camiones = crearCamiones(4);

    when(entregasRepo.getEntregas(any())).thenReturn(entregas);
    when(camionRepo.getCamionesDisponibles()).thenReturn(camiones);

    PlanRouteRequest mockRequest = mock(PlanRouteRequest.class);
    when(requestMapper.crearRequest(anyString(), anyList(), anyList())).thenReturn(mockRequest);
    when(routingApiClient.solicitarPlanificacion(any()))
        .thenReturn(new PlanRouteResponse("req-id-lote", "PENDING"));

    BatchJobResult result = job.ejecutar();

    assertNotNull(result);
    assertTrue(result.exitoso());

    verify(routingApiClient, times(2)).solicitarPlanificacion(mockRequest);
    verify(estadoRutasService, times(2))
        .registrarSolicitud(anyString(), eq("PENDING"), anyList());
  }

  @Test
  void ejecutar_ExcluyeEntregasEnEntregaDiariaNoFinalizada() {
    Entrega yaAsignada = new Entrega(
        4L, 14L, List.of(), "Escobar", -34.35, -58.78, 40.0, 0.8, 17L);
    Entrega nueva = new Entrega(
        21L, 15L, List.of(), "Luján", -34.57, -59.10, 20.0, 0.5, 18L);
    Camion camionExistente = new Camion(
        new ObjectId("6520a0000000000000000002"), 15.0, 2.8, 3500.0, "EF 456 GH");
    EntregaDiaria rutaActiva = new EntregaDiaria(
        LocalDate.now(),
        camionExistente,
        List.of(new Parada(1, yaAsignada, OffsetDateTime.now().plusHours(1))),
        OffsetDateTime.now(),
        OffsetDateTime.now().plusHours(3),
        180,
        50.0);

    when(entregasRepo.getEntregas(any())).thenReturn(List.of(yaAsignada, nueva));
    when(entregasRepo.getEntregasDiarias()).thenReturn(List.of(rutaActiva));
    when(camionRepo.getCamionesDisponibles()).thenReturn(List.of(camionExistente));

    PlanRouteRequest mockRequest = mock(PlanRouteRequest.class);
    when(requestMapper.crearRequest(anyString(), eq(List.of(nueva)), eq(List.of(camionExistente))))
        .thenReturn(mockRequest);
    when(routingApiClient.solicitarPlanificacion(mockRequest))
        .thenReturn(new PlanRouteResponse("req-nueva", "PENDING"));

    BatchJobResult result = job.ejecutar();

    assertNotNull(result);
    verify(requestMapper)
        .crearRequest(anyString(), eq(List.of(nueva)), eq(List.of(camionExistente)));
    verify(estadoRutasService)
        .registrarSolicitud(anyString(), eq("PENDING"), eq(List.of(21L)));
  }

  @Test
  void ejecutar_ExcluyeEntregasConPlanificacionEnVuelo() {
    Entrega enVuelo = new Entrega(
        21L, 15L, List.of(), "Luján", -34.57, -59.10, 20.0, 0.5, 18L);
    List<Camion> camiones = crearCamiones(2);

    when(entregasRepo.getEntregas(any())).thenReturn(List.of(enVuelo));
    when(estadoRutasService.obtenerEntregasEnPlanificacionPendiente()).thenReturn(Set.of(21L));
    when(camionRepo.getCamionesDisponibles()).thenReturn(camiones);

    BatchJobResult result = job.ejecutar();

    assertNull(result);
    verify(routingApiClient, never()).solicitarPlanificacion(any());
  }

  @Test
  void ejecutar_IncluyeEntregaSiParadaPreviaFueReplanificada() {
    Entrega replanificada = new Entrega(
        10L, 6L, List.of(), "Nuevo destino", -34.57, -58.53, 35.0, 1.5, 20L);
    Camion camion = new Camion(
        new ObjectId("6520a0000000000000000001"), 20.0, 3.2, 5000.0, "AB 123 CD");
    Parada paradaVieja = new Parada(1, replanificada, OffsetDateTime.now().minusDays(1));
    paradaVieja.setReplanificada(true);
    EntregaDiaria rutaVieja = new EntregaDiaria(
        LocalDate.now().minusDays(1),
        camion,
        List.of(paradaVieja),
        OffsetDateTime.now().minusDays(1),
        OffsetDateTime.now().minusDays(1).plusHours(2),
        120,
        30.0);

    when(entregasRepo.getEntregas(any())).thenReturn(List.of(replanificada));
    when(entregasRepo.getEntregasDiarias()).thenReturn(List.of(rutaVieja));
    when(camionRepo.getCamionesDisponibles()).thenReturn(List.of(camion));

    PlanRouteRequest mockRequest = mock(PlanRouteRequest.class);
    when(requestMapper.crearRequest(anyString(), eq(List.of(replanificada)), eq(List.of(camion))))
        .thenReturn(mockRequest);
    when(routingApiClient.solicitarPlanificacion(mockRequest))
        .thenReturn(new PlanRouteResponse("req-replan", "PENDING"));

    BatchJobResult result = job.ejecutar();

    assertNotNull(result);
    verify(routingApiClient, times(1)).solicitarPlanificacion(mockRequest);
  }

  private List<Entrega> crearEntregas(int cantidad) {
    List<Entrega> entregas = new ArrayList<>();
    for (int i = 0; i < cantidad; i++) {
      entregas.add(mock(Entrega.class));
    }
    return entregas;
  }
  private List<Camion> crearCamiones(int cantidad) {
    List<Camion> camiones = new ArrayList<>();
    for (int i = 0; i < cantidad; i++) {
      camiones.add(mock(Camion.class));
    }
    return camiones;
  }
}