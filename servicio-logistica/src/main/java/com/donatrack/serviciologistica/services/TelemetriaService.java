package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.entregas.EntregaDiaria;
import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.SeguimientoDto;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.exceptions.EntregaNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import com.donatrack.serviciologistica.repositories.EntregasRepository;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TelemetriaService
{
  private final CoordenadaRepository coordenadaRepository;
  private final CamionRepository camionRepository;
  private final EntregasRepository entregasRepository;

  public List<UbicacionCamionDto> getDashboard()
  {
    return this.coordenadaRepository.getUltimasCoordenadas().stream()
        .map(this::toUbicacionDto)
        .toList();
  }

  public SeguimientoDto getSeguimiento(ObjectId entregaId)
  {
    EntregaDiaria entregaDiaria = entregasRepository.getEntregaDiariaByEntregaId(entregaId);
    if (entregaDiaria == null) {
      throw new EntregaNullException("No existe entrega con id: " + entregaId);
    }
    Camion camion = entregaDiaria.getCamion();
    if (camion == null) {
      throw new CamionNullException("La entrega " + entregaId + " no tiene camión asignado");
    }
    Coordenada coordenada = coordenadaRepository.getUltimaCoordenada(camion.getId());
    Double latitud = coordenada != null ? coordenada.getLatitud() : null;
    Double longitud = coordenada != null ? coordenada.getLongitud() : null;
    return new SeguimientoDto(entregaId, camion.getId(), camion.getPatente(), latitud, longitud,
        coordenada != null ? coordenada.getTimestamp() : null);
  }

  private UbicacionCamionDto toUbicacionDto(Coordenada coordenada)
  {
    Camion camion = camionRepository.getCamionPorId(coordenada.getCamionId());
    if (camion == null) {
      throw new CamionNullException("No existe camión con id: " + coordenada.getCamionId());
    }
    return new UbicacionCamionDto(
        coordenada.getCamionId(),
        camion.getPatente(),
        coordenada.getLatitud(),
        coordenada.getLongitud(),
        coordenada.getTimestamp()
    );
  }
}
