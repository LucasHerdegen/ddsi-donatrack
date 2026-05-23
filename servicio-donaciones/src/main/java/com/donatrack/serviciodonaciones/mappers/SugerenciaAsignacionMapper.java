package com.donatrack.serviciodonaciones.mappers;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.SugerenciaAsignacion;
import com.donatrack.serviciodonaciones.dtos.asignacionDonaciones.SugerenciaAsignacionDto;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

@Component
public class SugerenciaAsignacionMapper {

  public SugerenciaAsignacionDto sugerenciaToSugerenciaDto(SugerenciaAsignacion sugerencia, DonacionSegmentadaDto donacion, List<EntidadBeneficiariaDto> entidades)
  {
    SugerenciaAsignacionDto.SugerenciaAsignacionDtoBuilder builder = SugerenciaAsignacionDto.builder().id(sugerencia.getId());

    builder.generacion(sugerencia.getFechaGeneracion())
        .donacion(donacion)
        .entidades(Collections.unmodifiableList(entidades))
        .estado(sugerencia.getEstado());

    return builder.build();
  }
}
