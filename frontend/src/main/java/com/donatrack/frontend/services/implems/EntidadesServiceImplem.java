package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto;
import com.donatrack.frontend.services.EntidadesService;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class EntidadesServiceImplem implements EntidadesService {

  @Override
  public List<EntidadBeneficiariaVistaDto> obtenerEntidades() {
    return DatosDeEjemplo.entidadesBeneficiarias();
  }
}
