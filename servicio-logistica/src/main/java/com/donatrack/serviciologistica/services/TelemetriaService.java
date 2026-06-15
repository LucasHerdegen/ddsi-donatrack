package com.donatrack.serviciologistica.services;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.domain.transportes.Coordenada;
import com.donatrack.serviciologistica.dtos.coordenadas.UbicacionCamionDto;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.repositories.CoordenadaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TelemetriaService
{
  private final CoordenadaRepository coordenadaRepository;
  private final CamionRepository camionRepository;

  public List<UbicacionCamionDto> getDashboard()
  {
    return this.coordenadaRepository.getUltimasCoordenadas().stream()
        .map(this::toUbicacionDto)
        .toList();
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
