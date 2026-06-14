package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import org.springframework.stereotype.Component;

@Component
public class DespacharStrategy implements TransicionStrategy
{
  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    donacion.despachar();
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.DESPACHAR;
  }
}
