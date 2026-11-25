package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.entregas.estados.TipoEstado;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.ParadaDto;
import com.donatrack.serviciologistica.dtos.rutas.RutaDto;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EstadoRutasService;
import com.donatrack.serviciologistica.services.RutasService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RutasServiceImpl implements RutasService {
  private final EntregasRepository entregasRepository;
  private final CamionRepository camionRepository;
  private final EstadoRutasService estadoRutasService;
  private final PublicadorService publicadorService;

  public RutasServiceImpl(
      EntregasRepository entregasRepository,
      CamionRepository camionRepository,
      EstadoRutasService estadoRutasService,
      PublicadorService publicadorService) {
    this.entregasRepository = entregasRepository;
    this.camionRepository = camionRepository;
    this.estadoRutasService = estadoRutasService;
    this.publicadorService = publicadorService;
  }

  @Override
  public synchronized void gestionarRutasErroneas(RequestWebhookError request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "FAILED");
    if (request.getError() != null) {
      log.warn("El motor de ruteo reporto fallo para requestId {}: {} - {}",
          request.getRequestId(), request.getError().getCode(), request.getError().getMessage());
    }
  }

  @Override
  public synchronized void gestionarRutasExitosas(RequestWebhookSuccess request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "COMPLETED");

    if (request.getData() == null || request.getData().routes() == null) {
      log.warn("Payload de webhook exitoso sin rutas para requestId {}", request.getRequestId());
      return;
    }

    Set<Long> entregasYaAsignadas = new HashSet<>(
        EntregaDiaria.extraerEntregaIdsActivos(this.entregasRepository.getEntregasDiarias()));
    List<RutaDto> rutas = request.getData().routes();

    for (RutaDto ruta : rutas) {
      Camion camion = resolverCamion(ruta.truckId());
      if (camion == null) {
        log.warn("Camion no encontrado para truckId: {}, omitiendo ruta", ruta.truckId());
        continue;
      }

      List<Parada> paradas = new ArrayList<>();
      List<Long> entregasPlanificadasEnRuta = new ArrayList<>();
      if (ruta.stops() != null) {
        for (ParadaDto paradaDto : ruta.stops()) {
          Entrega entrega = resolverEntrega(paradaDto.deliveryCode());
          if (entrega == null) {
            log.warn("Entrega no encontrada para deliveryCode: {}, parada {}",
                paradaDto.deliveryCode(), paradaDto.stopNumber());
            continue;
          }
          if (!esEntregaPlanificable(entrega, entregasYaAsignadas, camion.getPatente())) {
            continue;
          }
          if (entrega.getId() != null) {
            entregasYaAsignadas.add(entrega.getId());
            entregasPlanificadasEnRuta.add(entrega.getId());
          }
          paradas.add(new Parada(
              paradaDto.stopNumber(),
              entrega,
              paradaDto.estimatedArrivalTime()));
        }
      }

      if (paradas.isEmpty()) {
        log.info(
            "Ruta para camion {} sin paradas nuevas o validas para requestId {}, omitiendo",
            camion.getPatente(),
            request.getRequestId());
        continue;
      }

      double distancia = ruta.totalDistanceKm() != null ? ruta.totalDistanceKm() : 0.0;
      EntregaDiaria entregaDiaria = new EntregaDiaria(
          LocalDate.now(),
          camion,
          paradas,
          ruta.estimatedStartTime(),
          ruta.estimatedEndTime(),
          ruta.totalDurationMins(),
          distancia);

      this.entregasRepository.guardarEntregaDiaria(entregaDiaria);
      for (Long entregaId : entregasPlanificadasEnRuta) {
        this.publicadorService.publicarDonacionPlanificada(entregaId);
      }
    }
  }

  private boolean esEntregaPlanificable(
      Entrega entrega, Set<Long> entregasYaAsignadas, String patenteCamion) {
    Long entregaId = entrega.getId();
    if (entregaId != null && entregasYaAsignadas.contains(entregaId)) {
      log.warn(
          "Entrega {} ya pertenece a una ruta activa; se omite asignacion duplicada en camion {}",
          entregaId,
          patenteCamion);
      return false;
    }
    TipoEstado estado = entrega.getTipoEstado();
    if (estado != null && estado != TipoEstado.PENDIENTE) {
      log.warn(
          "Entrega {} se encuentra en estado {} y no es planificable; se omite en camion {}",
          entregaId,
          estado,
          patenteCamion);
      return false;
    }
    return true;
  }

  private Camion resolverCamion(String truckId) {
    if (truckId == null || truckId.isBlank()) {
      return null;
    }
    String limpio = truckId.trim();
    if (ObjectId.isValid(limpio)) {
      Camion porId = this.camionRepository.getCamionPorId(new ObjectId(limpio));
      if (porId != null) {
        return porId;
      }
    }
    return this.camionRepository.getCamionPorPatente(limpio);
  }

  private Entrega resolverEntrega(String deliveryCode) {
    if (deliveryCode == null || deliveryCode.isBlank()) {
      return null;
    }
    String limpio = deliveryCode.trim();
    try {
      Long id = Long.valueOf(limpio);
      Entrega porId = this.entregasRepository.getEntrega(id);
      if (porId != null) {
        return porId;
      }
    } catch (NumberFormatException ignored) {
      // deliveryCode no es numerico, se busca por codigo comercial
    }
    return this.entregasRepository.getEntregaPorCodigo(limpio);
  }
}

