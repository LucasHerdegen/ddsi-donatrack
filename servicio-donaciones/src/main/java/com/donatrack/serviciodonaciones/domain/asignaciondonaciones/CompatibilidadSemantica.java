package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CompatibilidadSemantica implements AlgoritmoAsignacion
{

  @Override
  public List<EntidadBeneficiaria> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidadesBeneficiarias
  )
  {
    return entidadesBeneficiarias.stream()
        .filter(entidad -> entidad.getNecesidades().stream()
            .anyMatch(necesidad ->
                necesidad.getSubcategoria().equals(donacion.getSubcategoria())
            )
        ).collect(Collectors.toList());
  }
}
