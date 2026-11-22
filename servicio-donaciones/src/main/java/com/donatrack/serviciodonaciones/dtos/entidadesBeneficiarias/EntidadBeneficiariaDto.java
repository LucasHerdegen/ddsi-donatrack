package com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias;

import com.donatrack.serviciodonaciones.dtos.donantes.UbicacionDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Collections;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Singular;

@Builder
@Getter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EntidadBeneficiariaDto {

  private Long id;
  private Long usuarioId;
  private String razonSocial;
  private UbicacionDto ubicacion;
  @Singular("necesidad")
  private List<NecesidadMaterialDto> necesidades;

  public List<NecesidadMaterialDto> getNecesidades() {
    return necesidades != null ? Collections.unmodifiableList(necesidades) : null;
  }
}
