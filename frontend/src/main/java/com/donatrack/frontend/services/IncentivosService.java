package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class IncentivosService {

  public List<CategoriaDonanteDto> obtenerCategorias() {
    return DatosDeEjemplo.categoriasDonante();
  }

  public List<MisionDto> obtenerMisiones() {
    return DatosDeEjemplo.misiones();
  }

  public List<InsigniaDto> obtenerInsignias() {
    return DatosDeEjemplo.insignias();
  }
}
