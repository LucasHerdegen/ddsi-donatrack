package com.donatrack.serviciodonaciones.dtos.clients;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class DonacionEntregadaDto
{
  private final Long donanteId;
  private final Long entidadBeneficiariaId;
}
