package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;
import com.donatrack.serviciodonaciones.domain.necesidadmaterial.NecesidadMaterial;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PrioridadSubatendidos implements AlgoritmoAsignacion
{

  @Override
  public List<EntidadBeneficiaria> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidadesBeneficiarias
  )
  {
    return entidadesBeneficiarias.stream()
        .sorted(Comparator.comparingInt(entidad -> entidad.getNecesidades().stream()
                .mapToInt(NecesidadMaterial::getCantidadRecibida)
                .sum()
            )
        ).collect(Collectors.toList()).subList(0, 10);
  }
}
