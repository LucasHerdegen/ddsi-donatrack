package com.donatrack.serviciodonaciones.domain.necesidadmaterial;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.donaciones.Subcategoria;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class NecesidadMaterial
{
  private Long id;
  private String descripcion;
  private Subcategoria subcategoria;
  private int cantidadSolicitada;
  private int cantidadRecibida;
  private boolean esRecurrente;
  private LocalDate fecha;
  private boolean esUrgente;

  public boolean esSatisfecha(NecesidadMaterial necesidad, DonacionSegmentada donacion)
  {
    return cantidadSolicitada >= cantidadRecibida;
  }

  public void asignarDonacion(DonacionSegmentada donacionSegmentada)
  {
    // TODO
  }
}