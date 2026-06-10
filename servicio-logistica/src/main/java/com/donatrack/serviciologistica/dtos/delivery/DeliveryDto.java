package com.donatrack.serviciologistica.dtos.delivery;

import com.donatrack.serviciologistica.dtos.bienes.BienDto;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
@Getter
public class DeliveryDto {
  private final String deliveryCode;
  private final String direccion;
  private final String latitud;
  private final String longitud;
  private final double peso;
  private final double volumen;
}
