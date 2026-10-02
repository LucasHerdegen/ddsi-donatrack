package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class EntidadesService {

  public List<EntidadBeneficiariaVistaDto> obtenerEntidades() {
    return DatosDeEjemplo.entidadesBeneficiarias();
  }
}
