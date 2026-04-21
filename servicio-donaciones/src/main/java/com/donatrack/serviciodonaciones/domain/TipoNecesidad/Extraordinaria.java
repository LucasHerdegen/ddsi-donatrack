package com.donatrack.serviciodonaciones.domain.TipoNecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadMaterial.NecesidadMaterial;

public class Extraordinaria implements Necesidad {
  private boolean esUrgente;

  @Override
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion) { //TODO Herdegen
    return necesidad.getCantidadSolicitada() <= necesidad.getCantidadRecibida();

  }


}