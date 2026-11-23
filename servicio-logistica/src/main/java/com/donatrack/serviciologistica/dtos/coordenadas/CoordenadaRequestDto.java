package com.donatrack.serviciologistica.dtos.coordenadas;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CoordenadaRequestDto {

  @NotNull(message = "La latitud es obligatoria")
  @DecimalMin(value = "-90.0", message = "La latitud debe estar entre -90 y 90")
  @DecimalMax(value = "90.0", message = "La latitud debe estar entre -90 y 90")
  private Double latitud;

  @NotNull(message = "La longitud es obligatoria")
  @DecimalMin(value = "-180.0", message = "La longitud debe estar entre -180 y 180")
  @DecimalMax(value = "180.0", message = "La longitud debe estar entre -180 y 180")
  private Double longitud;
}
