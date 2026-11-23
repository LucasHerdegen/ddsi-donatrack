package com.donatrack.serviciologistica.batch;

import com.donatrack.serviciologistica.clients.RoutingApiClient;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteRequest;
import com.donatrack.serviciologistica.dtos.rutas.PlanRouteResponse;
import com.donatrack.serviciologistica.mappers.RoutingRequestMapper;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EstadoRutasService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

@Component
public class AsignacionRutasJob implements BatchJob {

  private final EntregasRepository entregasRepo;
  private final CamionRepository camionRepo;
  private final RoutingRequestMapper requestMapper;
  private final RoutingApiClient routingApiClient;
  private final EstadoRutasService estadoRutasService;
  private final AtomicBoolean ejecutando = new AtomicBoolean(false);
  private static final double MAXIMO_LOTES = 100.0;

  public AsignacionRutasJob(
      EntregasRepository entregasRepo,
      CamionRepository camionRepo,
      RoutingRequestMapper requestMapper,
      RoutingApiClient routingApiClient,
      EstadoRutasService estadoRutasService
  ) {
    this.entregasRepo = entregasRepo;
    this.camionRepo = camionRepo;
    this.requestMapper = requestMapper;
    this.routingApiClient = routingApiClient;
    this.estadoRutasService = estadoRutasService;
  }

  @Override
  public String getNombre() {
    return "Asignacion Rutas";
  }

  @Override
  public BatchJobResult ejecutar() {
    if (!ejecutando.compareAndSet(false, true)) {
      var ahora = LocalDateTime.now();
      return new BatchJobResult(
          getNombre(), ahora, ahora, 0, 0, false,
          "Job omitido, ya hay una ejecucion en curso"
      );
    }

    var inicio = LocalDateTime.now();
    int procesados = 0;
    int errores = 0;

    try {
      var entregasPendientes = entregasRepo.getEntregas(
          e -> e.getEstado().getTipoEstado() == TipoEstado.PENDIENTE);
      var camionesDisponibles = camionRepo.getCamionesDisponibles();

      if (entregasPendientes == null || entregasPendientes.isEmpty()
          || camionesDisponibles == null || camionesDisponibles.isEmpty()) {
        return null;
      }
      procesados = entregasPendientes.size();
      if (entregasPendientes.size() <= MAXIMO_LOTES) {
        String requestId = UUID.randomUUID().toString();

        PlanRouteRequest requestPayload = requestMapper.crearRequest(
            requestId, entregasPendientes, camionesDisponibles);

        PlanRouteResponse response = routingApiClient.solicitarPlanificacion(requestPayload);

        estadoRutasService.registrarSolicitud(requestId, response.status());
      } else {
        int cantidadSublistasEntregas = (int) Math.ceil(
            (double) entregasPendientes.size() / MAXIMO_LOTES);

        int cantidadSublistasCamiones = Math.min(
            cantidadSublistasEntregas, camionesDisponibles.size());

        List<List<Entrega>> lotesEntregas = dividirEquitativamente(
            entregasPendientes, cantidadSublistasEntregas);

        lotesEntregas = lotesEntregas.subList(0, cantidadSublistasCamiones);

        List<List<Camion>> lotesCamiones = dividirEquitativamente(
            camionesDisponibles, cantidadSublistasCamiones);

        for (int i = 0; i < cantidadSublistasCamiones; i++) {
          List<Entrega> loteEntregas = lotesEntregas.get(i);
          List<Camion> loteCamiones = lotesCamiones.get(i);

          String requestId = UUID.randomUUID().toString();

          PlanRouteRequest requestPayload = requestMapper.crearRequest(
              requestId, loteEntregas, loteCamiones);

          PlanRouteResponse response = routingApiClient.solicitarPlanificacion(requestPayload);

          estadoRutasService.registrarSolicitud(requestId, response.status());
        }
      }
    } finally {
      ejecutando.set(false);
    }
    var fin = LocalDateTime.now();
    return new BatchJobResult(
        getNombre(), inicio, fin, procesados, errores,
        true,
        String.format("Asignacion completada: %d procesadas, %d errores",
            procesados, errores)
    );
  }

  private <T> List<List<T>> dividirEquitativamente(List<T> lista, int particiones) {
    List<List<T>> resultado = new ArrayList<>();

    if (particiones <= 0 || lista.isEmpty()) {
      return resultado;
    }

    int baseSize = lista.size() / particiones;
    int resto = lista.size() % particiones;

    int offset = 0;
    for (int i = 0; i < particiones; i++) {
      int size = baseSize + (i < resto ? 1 : 0);

      if (size > 0) {
        resultado.add(lista.subList(offset, offset + size));
      } else {
        resultado.add(new ArrayList<>());
      }

      offset += size;
    }

    return resultado;
  }
}
