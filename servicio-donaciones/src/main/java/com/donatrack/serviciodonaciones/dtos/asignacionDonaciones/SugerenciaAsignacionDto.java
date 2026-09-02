package com.donatrack.serviciodonaciones.dtos.asignacionDonaciones;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.EstadoSugerencia;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import lombok.Singular;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Builder
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SugerenciaAsignacionDto
{
  private Long id;
  private LocalDateTime generacion;
  private DonacionSegmentadaDto donacion;
  @Singular("entidad")
  private List<EntidadBeneficiariaDto> entidades;
  private EstadoSugerencia estado;
  public List<EntidadBeneficiariaDto> getentidades()
  {
    return entidades != null ? Collections.unmodifiableList(entidades) : null;
  }
}
