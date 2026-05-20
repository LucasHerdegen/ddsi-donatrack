package com.donatrack.serviciodonaciones.repositories;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;

public interface SugerenciaRepository {
  SugerenciaAsignacion save(SugerenciaAsignacion sugerencia);
}
