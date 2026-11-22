package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.entregas.Entrega;
import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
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
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.scheduling.annotation.Async;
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
  @Async
  public void gestionarRutasErroneas(RequestWebhookError request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "FAILED");
    if (request.getError() != null) {
      log.warn("El motor de ruteo reporto fallo para requestId {}: {} - {}",
          request.getRequestId(), request.getError().getCode(), request.getError().getMessage());
    }
  }

  @Override
  @Async
  public void gestionarRutasExitosas(RequestWebhookSuccess request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "COMPLETED");

    if (request.getData() == null || request.getData().routes() == null) {
      log.warn("Payload de webhook exitoso sin rutas para requestId {}", request.getRequestId());
      return;
    }

    List<RutaDto> rutas = request.getData().routes();

    for (RutaDto ruta : rutas) {
      Camion camion = resolverCamion(ruta.truckId());
      if (camion == null) {
        log.warn("Camion no encontrado para truckId: {}, omitiendo ruta", ruta.truckId());
        continue;
      }

      List<Parada> paradas = new ArrayList<>();
      if (ruta.stops() != null) {
        for (ParadaDto paradaDto : ruta.stops()) {
          Entrega entrega = resolverEntrega(paradaDto.deliveryCode());
          if (entrega != null) {
            paradas.add(new Parada(
                paradaDto.stopNumber(),
                entrega,
                paradaDto.estimatedArrivalTime()));
            this.publicadorService.publicarDonacionPlanificada(entrega.getId());
          } else {
            log.warn("Entrega no encontrada para deliveryCode: {}, parada {}",
                paradaDto.deliveryCode(), paradaDto.stopNumber());
          }
        }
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
    }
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

