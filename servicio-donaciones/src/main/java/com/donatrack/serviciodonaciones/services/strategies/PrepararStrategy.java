package com.donatrack.serviciodonaciones.services.strategies;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.states.EstadosDonacion;
import com.donatrack.serviciodonaciones.domain.states.TipoEstadoDonacion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicion;
import com.donatrack.serviciodonaciones.dtos.transiciones.ComandoTransicionDto;
import org.springframework.stereotype.Component;

@Component
public class PrepararStrategy implements TransicionStrategy
{
  @Override
  public void ejecutar(DonacionSegmentada donacion, ComandoTransicionDto comandoTransicion)
  {
    if (donacion.getTipoEstado() == TipoEstadoDonacion.LISTA_PARA_ENTREGAR)
    {
      return;
    }
    EstadosDonacion.getEstado(donacion.getTipoEstado()).pasarEstado(donacion, TipoEstadoDonacion.LISTA_PARA_ENTREGAR);
  }

  @Override
  public ComandoTransicion getComando()
  {
    return ComandoTransicion.PREPARAR;
  }
}
