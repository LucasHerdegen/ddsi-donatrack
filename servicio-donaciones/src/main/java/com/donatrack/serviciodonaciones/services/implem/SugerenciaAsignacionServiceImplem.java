package com.donatrack.serviciodonaciones.services.implem;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.exceptions.DonacionNullException;
import com.donatrack.serviciodonaciones.repositories.implem.SugerenciaRepositoryImplem;
import com.donatrack.serviciodonaciones.services.SugerenciaAsignacionService;
import org.springframework.stereotype.Service;

@Service
public class SugerenciaAsignacionServiceImplem implements SugerenciaAsignacionService {
  private SugerenciaRepositoryImplem sugerenciaRepository;

  public SugerenciaAsignacionServiceImplem(SugerenciaRepositoryImplem sugerenciaRepository) {
    this.sugerenciaRepository = sugerenciaRepository;
  }

  @Override
  public SugerenciaAsignacionDto getSugerencia(Long id)
  {
    var sugerencia = this.sugerenciaRepository.getSugerencia(id);

    if (sugerencia == null)
    {
      // TODO: null exception sugerencia
    }

    //TODO: resto de get sugerencia

    return null;
  }

}
