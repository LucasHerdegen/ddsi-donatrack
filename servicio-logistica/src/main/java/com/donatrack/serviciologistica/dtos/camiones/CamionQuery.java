package com.donatrack.serviciologistica.dtos.camiones;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CamionQuery {

  @Builder.Default
  private Integer page = 1;

  @Builder.Default
  private Integer size = 10;

  private String patente;
}
