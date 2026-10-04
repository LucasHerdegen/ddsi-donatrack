package com.donatrack.frontend.services.implems;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.services.IncentivosService;
import org.springframework.stereotype.Service;

import java.util.List;
import com.donatrack.frontend.mocks.DatosDeEjemplo;

@Service
public class IncentivosServiceImplem implements IncentivosService {

  @Override
  public List<CategoriaDonanteDto> obtenerCategorias() {
    return DatosDeEjemplo.categoriasDonante();
  }

  @Override
  public List<MisionDto> obtenerMisiones() {
    return DatosDeEjemplo.misiones();
  }

  @Override
  public List<InsigniaDto> obtenerInsignias() {
    return DatosDeEjemplo.insignias();
  }
}
