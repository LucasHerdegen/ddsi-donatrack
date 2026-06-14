package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import org.springframework.stereotype.Component;

@Component
public class RegistrarFallaStrategy implements TransicionStrategy
{
  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    donacion.registrarFalla(comandoTransicion.getJustificacion());
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.FALLAR;
  }
}
