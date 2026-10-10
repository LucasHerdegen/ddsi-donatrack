package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDonanteDto;
import com.donatrack.frontend.dto.vistas.InsigniaDto;
import com.donatrack.frontend.dto.vistas.MisionDto;
import java.util.List;

import com.donatrack.frontend.dto.vistas.SesionUsuario;

public interface IncentivosService {
  List<CategoriaDonanteDto> obtenerCategorias(SesionUsuario sesion);
  List<MisionDto> obtenerMisiones(SesionUsuario sesion);
  List<InsigniaDto> obtenerInsignias(SesionUsuario sesion);
}
