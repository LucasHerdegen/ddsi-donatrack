package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.EntidadBeneficiariaVistaDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadesDonanteService {

  public List<EntidadBeneficiariaVistaDto> obtenerEntidades() {
    return DatosDeEjemplo.entidadesBeneficiarias();
  }
}
