package com.donatrack.serviciodonaciones.domain.asignaciondonaciones;

import com.donatrack.serviciodonaciones.domain.donaciones.DonacionSegmentada;
import com.donatrack.serviciodonaciones.domain.entidadbeneficiaria.EntidadBeneficiaria;

import java.util.List;

public interface AlgoritmoAsignacion
{
  List<EntidadBeneficiaria> asignar(
      DonacionSegmentada donacion,
      List<EntidadBeneficiaria> entidadesBeneficiarias
  );
}
