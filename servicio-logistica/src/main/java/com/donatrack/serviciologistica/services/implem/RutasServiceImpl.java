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

  RutasServiceImpl(EntregasRepository entregasRepository, CamionRepository camionRepository, EstadoRutasService estadoRutasService) {
    this.entregasRepository = entregasRepository;
    this.camionRepository = camionRepository;
    this.estadoRutasService = estadoRutasService;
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
        List<Parada> paradas = ruta.stops().stream().map(parada -> new Parada(parada.stopNumber(), this.entregasRepository.getEntrega(new ObjectId(parada.deliveryCode())), parada.estimatedArrivalTime())).toList();

        EntregaDiaria entregaDiaria = new EntregaDiaria(LocalDate.now(), camion, paradas, ruta.estimatedStartTime(), ruta.estimatedEndTime(), ruta.totalDurationMins(), ruta.totalDistanceKm());

        this.entregasRepository.guardarEntregaDiaria(entregaDiaria);
      }
    }
  }
}
