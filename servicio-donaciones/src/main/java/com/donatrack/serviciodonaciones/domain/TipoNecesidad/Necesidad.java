package com.donatrack.serviciodonaciones.domain.TipoNecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadMaterial.NecesidadMaterial;

public interface Necesidad {
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion); //TODO Herdeger
}
