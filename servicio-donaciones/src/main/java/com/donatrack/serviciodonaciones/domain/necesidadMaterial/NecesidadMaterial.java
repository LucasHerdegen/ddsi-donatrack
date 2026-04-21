package com.donatrack.serviciodonaciones.domain.necesidadMaterial;

import com.donatrack.serviciodonaciones.domain.TipoNecesidad.Necesidad;
import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import lombok.Data;

@Data
public class NecesidadMaterial {
  private String descripcion;
  private SubCategoria subcategoria; //TODO Thiago
  private Necesidad tipoNecesidad; //TODO Lautaro
  private int cantidadSolicitada;
  private int cantidadRecibida;

  public boolean esSatisfecha(Donacion donacion) {
    return tipoNecesidad.esSatisfecha(this, donacion);
  }
}