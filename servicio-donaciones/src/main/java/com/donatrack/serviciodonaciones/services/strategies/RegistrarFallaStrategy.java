package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import org.springframework.stereotype.Component;

@Component
public class RegistrarFallaStrategy implements TransicionStrategy
{
  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    donacion.setJustificacion(comandoTransicion.getJustificacion());
    donacion.pasarEstado(TipoEstadoDonacion.ENTREGA_FALLIDA);
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.FALLAR;
  }
}
