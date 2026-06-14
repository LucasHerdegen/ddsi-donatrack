package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;


import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.util.Collections;
import java.util.List;

@Builder
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EntidadBeneficiariaDto
{
  private Long id;
  private String razonSocial;
  private String direccion;
  @Singular("necesidad")
  private List<NecesidadMaterialDto> necesidades;

  public List<NecesidadMaterialDto> getNecesidades() {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : null;
  }
}
