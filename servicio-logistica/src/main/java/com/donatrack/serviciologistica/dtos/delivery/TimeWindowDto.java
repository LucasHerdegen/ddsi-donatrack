package com.donatrack.serviciologistica.dtos.delivery;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class TimeWindowDto {
  private String comienzo;
  private String fin;
}

//por ahora los dejo como strings pero se puede ver mas adelante de gestionarlos con formatos de fecha
