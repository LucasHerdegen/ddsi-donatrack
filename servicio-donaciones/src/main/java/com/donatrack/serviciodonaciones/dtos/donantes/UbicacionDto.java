package com.donatrack.serviciodonaciones.dtos.donantes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UbicacionDto
{
  private double latitud;
  private double longitud;
  private String barrio;
}
