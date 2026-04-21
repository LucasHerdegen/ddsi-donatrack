package com.donatrack.serviciodonaciones.domain.tiponecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Extraordinaria implements Necesidad {
  private boolean esUrgente;

  @Override
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion) {
    return necesidad.getCantidadSolicitada() <= necesidad.getCantidadRecibida();
  }
}