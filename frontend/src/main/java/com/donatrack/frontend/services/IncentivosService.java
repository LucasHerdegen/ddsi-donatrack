package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import java.util.List;
import java.util.Optional;

public interface IncentivosService {
  List<CategoriaDonanteDto> obtenerCategorias(SesionUsuario sesion);

  List<MisionDto> obtenerMisiones(SesionUsuario sesion);

  List<InsigniaDto> obtenerInsignias(SesionUsuario sesion);

  Optional<Boolean> obtenerVisibilidadInsignias(SesionUsuario sesion);

  void actualizarVisibilidadInsignias(SesionUsuario sesion, boolean visible);
}
