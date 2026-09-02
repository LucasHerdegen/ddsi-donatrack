package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;

public interface SugerenciaAsignacionService {
  SugerenciaAsignacionDto getSugerencia(Long id);
}
