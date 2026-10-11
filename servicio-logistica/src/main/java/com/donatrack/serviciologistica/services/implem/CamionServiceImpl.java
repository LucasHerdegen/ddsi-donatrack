package com.donatrack.serviciologistica.services.implem;

import com.donatrack.serviciologistica.domain.transportes.Camion;
import com.donatrack.serviciologistica.dtos.camiones.CamionDto;
import com.donatrack.serviciologistica.dtos.camiones.RequestCreacionCamion;
import com.donatrack.serviciologistica.exceptions.CamionNullException;
import com.donatrack.serviciologistica.repositories.CamionRepository;
import com.donatrack.serviciologistica.services.CamionService;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
class CamionServiceImpl implements CamionService {
  private final CamionRepository camionRepository;

  public CamionServiceImpl(CamionRepository camionRepository) {
    this.camionRepository = camionRepository;
  }

  @Override
  public CamionDto obtenerCamion(ObjectId id) {
    Camion camion = this.camionRepository.getCamionPorId(id);

    if (camion == null) {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    return new CamionDto(camion.getId().toHexString(), camion.getVolumen(), camion.getCapacidadCarga(), camion.getAltura(), camion.getPatente());
  }

  @Override
  public void crearCamion(RequestCreacionCamion camionDto) {
    Camion camion = new Camion(camionDto.volumen(), camionDto.altura(), camionDto.capacidadCarga(), camionDto.patente());
    this.camionRepository.guardarCamion(camion);
  }

  @Override
  public void modificarCamion(ObjectId id, CamionDto camionDto) {
    Camion camion = this.camionRepository.getCamionPorId(id);
    if (camion == null) {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    camion.setVolumen(camionDto.getVolumen());
    camion.setPatente(camionDto.getPatente());
    camion.setAltura(camionDto.getAltura());
    camion.setCapacidadCarga(camionDto.getCapacidadCarga());

    this.camionRepository.guardarCamion(camion);
  }

  @Override
  public void eliminarCamion(ObjectId id) {
    Camion camion = this.camionRepository.getCamionPorId(id);

    if (camion == null) {
      throw new CamionNullException("No se encontro el camion con ID " + id.toString());
    }

    this.camionRepository.eliminarCamion(camion);
  }

  @Override
  public List<CamionDto> obtenerCamiones() {
    List<Camion> camiones = this.camionRepository.getCamiones();

    return camiones.stream().map(C -> new CamionDto(C.getId().toHexString(), C.getVolumen(), C.getCapacidadCarga(), C.getAltura(), C.getPatente())).toList();
  }
}
