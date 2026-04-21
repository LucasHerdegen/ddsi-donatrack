package com.donatrack.serviciodonaciones.domain.TipoNecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadMaterial.NecesidadMaterial;
import java.time.LocalDate;

public class Recurrente implements Necesidad {
  private LocalDate fecha;

  @Override
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion) { //TODO herdegen Thiago
    LocalDate hoy = LocalDate.now();

    if(donacion.getSubCategoria().getNombre().equals(necesidad.getSubcategoria().getNombre())) {
      necesidad.setCantidadRecibida(necesidad.getCantidadRecibida() + donacion.cantidad());
    }
    return (necesidad.getCantidadSolicitada() == necesidad.getCantidadRecibida()) && !hoy.isAfter(fecha);

  }
}
