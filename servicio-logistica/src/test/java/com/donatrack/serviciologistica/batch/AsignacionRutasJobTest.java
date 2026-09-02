package com.donatrack.serviciologistica.batch;

import com.donatrack.serviciologistica.clients.RoutingApiClient;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteResponse;
import com.donatrack.serviciologistica.mappers.RoutingRequestMapper;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EstadoRutasService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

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
    verify(estadoRutasService, times(1)).registrarSolicitud(anyString(), eq("PENDING"));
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
    verify(estadoRutasService, times(2)).registrarSolicitud(anyString(), eq("PENDING"));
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