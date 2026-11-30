package com.donatrack.serviciologistica.batch;

import com.donatrack.serviciologistica.clients.RoutingApiClient;
import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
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
      var todasPendientes = entregasRepo.getEntregas(
          e -> e.getEstado().getTipoEstado() == TipoEstado.PENDIENTE);
      var camionesDisponibles = camionRepo.getCamionesDisponibles();

      if (todasPendientes == null || todasPendientes.isEmpty()
          || camionesDisponibles == null || camionesDisponibles.isEmpty()) {
        return null;
      }

      List<Entrega> entregasPendientes = filtrarEntregasPlanificables(todasPendientes);
      if (entregasPendientes.isEmpty()) {
        log.info(
            "No hay entregas pendientes sin ruta asignada o planificación en curso; se omite lote");
        return null;
      }

      procesados = entregasPendientes.size();
      if (entregasPendientes.size() <= MAXIMO_LOTES) {
        enviarLote(entregasPendientes, camionesDisponibles);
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
          enviarLote(lotesEntregas.get(i), lotesCamiones.get(i));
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

  private void enviarLote(List<Entrega> loteEntregas, List<Camion> loteCamiones) {
    String requestId = UUID.randomUUID().toString();
    PlanRouteRequest requestPayload = requestMapper.crearRequest(
        requestId, loteEntregas, loteCamiones);
    PlanRouteResponse response = routingApiClient.solicitarPlanificacion(requestPayload);
    List<Long> entregaIds = loteEntregas.stream()
        .map(Entrega::getId)
        .filter(id -> id != null && id > 0)
        .toList();
    String estado = response != null ? response.status() : null;
    estadoRutasService.registrarSolicitud(requestId, estado, entregaIds);
  }

  private List<Entrega> filtrarEntregasPlanificables(List<Entrega> todasPendientes) {
    Set<Long> entregasEnRutaActiva =
        EntregaDiaria.extraerEntregaIdsActivos(entregasRepo.getEntregasDiarias());
    Set<Long> entregasEnVuelo = estadoRutasService.obtenerEntregasEnPlanificacionPendiente();
    Set<Long> idsIncluidos = new HashSet<>();
    List<Entrega> planificables = new ArrayList<>();

    for (Entrega entrega : todasPendientes) {
      if (entrega == null) {
        continue;
      }
      Long entregaId = entrega.getId();
      if (entregaId != null && entregaId > 0) {
        if (entregasEnRutaActiva.contains(entregaId)
            || entregasEnVuelo.contains(entregaId)
            || !idsIncluidos.add(entregaId)) {
          log.debug(
              "Omitiendo entrega {} de planificación por pertenecer a ruta activa o lote en curso",
              entregaId);
          continue;
        }
      }
      planificables.add(entrega);
    }
    return planificables;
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
