package com.donatrack.serviciodonaciones.domain.donantes;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.Embeddable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class Ubicacion
{
  @Column(name = "latitud")
  private double latitud;

  @Column(name = "longitud")
  private double longitud;

  @Column(name = "barrio", columnDefinition = "VARCHAR(50)")
  private String barrio;

  @Column(name = "direccion", columnDefinition = "TEXT")
  private String direccion;
}
