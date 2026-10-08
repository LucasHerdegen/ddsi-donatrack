package com.donatrack.serviciologistica.services.implem;


import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.entregas.Parada;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.rutas.RutaDto;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookError;
import com.donatrack.serviciologistica.dtos.webhook.RequestWebhookSuccess;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import com.donatrack.serviciologistica.services.EstadoRutasService;
import com.donatrack.serviciologistica.services.RutasService;
import java.time.LocalDate;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class RutasServiceImpl implements RutasService {
  private final EntregasRepository entregasRepository;
  private final CamionRepository camionRepository;
  private final EstadoRutasService estadoRutasService;
  private final PublicadorService publicadorService;

  RutasServiceImpl(EntregasRepository entregasRepository, CamionRepository camionRepository, EstadoRutasService estadoRutasService, PublicadorService publicadorService) {
    this.entregasRepository = entregasRepository;
    this.camionRepository = camionRepository;
    this.estadoRutasService = estadoRutasService;
    this.publicadorService = publicadorService;
  }

  @Override
  @Async
  public void gestionarRutasErroneas(RequestWebhookError request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "FAILED");
  }


  @Override
  @Async
  public void gestionarRutasExitosas(RequestWebhookSuccess request) {
    estadoRutasService.actualizarEstado(request.getRequestId(), "COMPLETED");

    List<RutaDto> rutas = request.getData().routes();

    for (RutaDto ruta : rutas) {
      if (ObjectId.isValid(ruta.truckId())) {
        Camion camion = this.camionRepository.getCamionPorId(new ObjectId(ruta.truckId()));

        List<Parada> paradas = ruta.stops().stream().map(
                        parada -> new Parada(parada.stopNumber(), this.entregasRepository.getEntrega(Long.valueOf(parada.deliveryCode())), parada.estimatedArrivalTime()))
                .toList();

        paradas.forEach(p -> this.publicadorService.publicarDonacionPlanificada(p.getEntrega().getId()));

        EntregaDiaria entregaDiaria = new EntregaDiaria(LocalDate.now(), camion, paradas, ruta.estimatedStartTime(), ruta.estimatedEndTime(), ruta.totalDurationMins(), ruta.totalDistanceKm());

        this.entregasRepository.guardarEntregaDiaria(entregaDiaria);
      }
    }
  }
}
