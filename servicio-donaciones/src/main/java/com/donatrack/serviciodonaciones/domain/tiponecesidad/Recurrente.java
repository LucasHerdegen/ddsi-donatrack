package com.donatrack.serviciodonaciones.domain.tiponecesidad;

import com.donatrack.serviciodonaciones.domain.donaciones.Donacion;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Recurrente implements Necesidad {
  private LocalDate fecha;

  @Override
  public boolean esSatisfecha(NecesidadMaterial necesidad, Donacion donacion) {
    LocalDate hoy = LocalDate.now();

    if (donacion.getSubcategoria().getNombre().equals(necesidad.getSubcategoria().getNombre())) {
      necesidad.setCantidadRecibida(necesidad.getCantidadRecibida() + donacion.cantidad());
    }

    return (necesidad.getCantidadSolicitada() == necesidad.getCantidadRecibida())
        && !hoy.isAfter(fecha);
  }
}
