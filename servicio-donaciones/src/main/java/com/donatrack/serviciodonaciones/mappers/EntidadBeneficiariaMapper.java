package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EntidadBeneficiariaMapper {

  private final NecesidadMapper necesidadMapper;
  private final UbicacionMapper ubicacionMapper;

  public EntidadBeneficiariaDto entidadToEntidadDto(EntidadBeneficiaria entidad) {
    EntidadBeneficiariaDto.EntidadBeneficiariaDtoBuilder builder =
        EntidadBeneficiariaDto.builder()
            .id(entidad.getId())
            .usuarioId(entidad.getUsuarioId());

    builder.razonSocial(entidad.getRazonSocial())
        .ubicacion(ubicacionMapper.ubicacionToUbicacionDto(entidad.getUbicacion()))
        .necesidades(Collections.unmodifiableList(mapNecesidades(entidad.getNecesidades())));

    return builder.build();
  }

  public List<NecesidadMaterialDto> mapNecesidades(List<NecesidadMaterial> necesidades) {
    if (necesidades == null) {
      return Collections.emptyList();
    }
    return necesidades.stream()
        .map(n -> necesidadMapper.necesidadToNecesidadDto(n))
        .collect(Collectors.toList());
  }
}
