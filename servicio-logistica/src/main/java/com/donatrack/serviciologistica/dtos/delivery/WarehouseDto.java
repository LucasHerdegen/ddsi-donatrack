package com.donatrack.serviciologistica.dtos.delivery;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class WarehouseDto {
  private double latitud;
  private double longitud;
  private String direccion;
}
