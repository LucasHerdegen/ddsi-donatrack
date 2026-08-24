package com.donatrack.serviciodonaciones.domain.donantes;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Ubicacion
{
  private double latitud;
  private double longitud;
  private String barrio;
}
