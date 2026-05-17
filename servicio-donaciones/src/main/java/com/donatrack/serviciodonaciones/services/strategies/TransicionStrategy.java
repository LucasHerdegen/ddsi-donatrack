package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;

public interface TransicionStrategy
{
  void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion);

  ComandoTransicion getComando();
}
