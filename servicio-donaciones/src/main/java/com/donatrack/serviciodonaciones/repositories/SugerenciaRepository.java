package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;

public interface SugerenciaRepository {
  SugerenciaAsignacion save(SugerenciaAsignacion sugerencia);

  SugerenciaAsignacion getSugerencia(Long id);
}
