package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.services.CamionService;
import org.springframework.stereotype.Service;

@Service
class CamionServiceImpl implements CamionService {
  private final CamionRepository camionRepository;

  public CamionServiceImpl(CamionRepository camionRepository) {
    this.camionRepository = camionRepository;
  }

  @Override
  public CamionDto obtenerCamion(Long id) {
    Camion camion = this.camionRepository.getCamionPorId(id);

    if (camion == null) {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    return new CamionDto(camion.getId(), camion.getVolumen(), camion.getCapacidadCarga(), camion.getAltura(), camion.getPatente());
  }

  @Override
  public void crearCamion(CamionDto camionDto) {
    Camion camion = new Camion(camionDto.getVolumen(), camionDto.getCapacidadCarga(), camionDto.getCapacidadCarga(), camionDto.getPatente());
    this.camionRepository.guardarCamion(camion);
  }

  @Override
  public void modificarCamion(Long id, CamionDto camionDto) {
    Camion camion = this.camionRepository.getCamionPorId(id);
    if (camion == null)
    {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    camion.setVolumen(camionDto.getVolumen());
    camion.setPatente(camionDto.getPatente());
    camion.setAltura(camionDto.getAltura());
    camion.setCapacidadCarga(camionDto.getCapacidadCarga());

    this.camionRepository.guardarCamion(camion);
  }

  @Override
  public void eliminarCamion(Long id) {
    Camion camion = this.camionRepository.getCamionPorId(id);

    if (camion == null)
    {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    this.camionRepository.eliminarCamion(camion);
  }
}
