package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import com.donatrack.serviciodonaciones.domain.tiponecesidad.Necesidad;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NecesidadMaterial {
  private String descripcion;
  private Subcategoria subcategoria;
  private Necesidad tipoNecesidad;
  private int cantidadSolicitada;
  private int cantidadRecibida;

  public boolean esSatisfecha(Donacion donacion) {
    return tipoNecesidad.esSatisfecha(this, donacion);
  }
}