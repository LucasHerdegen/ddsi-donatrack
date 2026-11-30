package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto;
import java.util.List;

public interface EntidadesService {
  List<EntidadBeneficiariaDto> obtenerEntidades(String razonSocial);
}
