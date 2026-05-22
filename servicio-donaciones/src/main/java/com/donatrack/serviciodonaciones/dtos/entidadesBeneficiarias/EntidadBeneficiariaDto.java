package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;


import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;

import java.util.Collections;
import java.util.List;

public record EntidadBeneficiariaDto(Long id, String razonSocial, String direccion, List<NecesidadMaterialDto> necesidades)
{
  public EntidadBeneficiariaDto {
    necesidades = necesidades != null ? List.copyOf(necesidades) : null;
  }

  @Override
  public List<NecesidadMaterialDto> necesidades() {
    return Collections.unmodifiableList(necesidades);
  }
}
