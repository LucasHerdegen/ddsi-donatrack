package com.donatrack.serviciodonaciones.domain.tiponecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;

public interface Necesidad {
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion);
}
