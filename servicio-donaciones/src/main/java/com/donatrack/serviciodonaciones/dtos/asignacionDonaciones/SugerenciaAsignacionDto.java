package com.donatrack.serviciodonaciones.dtos.asignacionDonaciones;

import com.donatrack.serviciodonaciones.domain.asignaciondonaciones.EstadoSugerencia;
import com.donatrack.serviciodonaciones.dtos.donacionSegmentada.DonacionSegmentadaDto;
import com.donatrack.serviciodonaciones.dtos.entidadesBeneficiarias.EntidadBeneficiariaDto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record SugerenciaAsignacionDto(Long id, LocalDateTime generacion, DonacionSegmentadaDto donacion,
                                      List<EntidadBeneficiariaDto> entidades, EstadoSugerencia estado)
{
  public SugerenciaAsignacionDto
  {
    entidades = entidades != null ? new ArrayList<>(entidades) : null;
  }

  @Override
  public List<EntidadBeneficiariaDto> entidades()
  {
    return entidades != null ? Collections.unmodifiableList(entidades) : null;
  }
}
