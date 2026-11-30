package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CategoriaDto;
import com.donatrack.frontend.dto.vistas.DonacionFiltroDto;
import com.donatrack.frontend.dto.vistas.EstadoDto;
import com.donatrack.frontend.dto.vistas.PaginaDonacionesFiltradasDto;
import com.donatrack.frontend.dto.vistas.ResultadoLanding;
import com.donatrack.frontend.dto.vistas.ResultadoMarcadores;
import com.donatrack.frontend.dto.vistas.SesionUsuario;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import com.donatrack.frontend.forms.RegistroDonanteJuridicoForm;
import com.donatrack.frontend.forms.RegistroEntidadForm;
import com.donatrack.frontend.forms.RegistroPersonaDonanteForm;

import java.util.List;

public interface DonacionesService {
  List<EstadoDto> obtenerEstados();
  List<CategoriaDto> obtenerCategorias();
  List<SubcategoriaDto> obtenerSubcategorias(Long categoriaId);
  List<SubcategoriaDto> obtenerTodasSubcategorias();
  List<DonacionFiltroDto> obtenerDonacionesFiltradas(Long estadoId, Long categoriaId, List<Long> subcategoriaIds, SesionUsuario sesion);
  PaginaDonacionesFiltradasDto obtenerDonacionesFiltradasPaginadas(
      Long estadoId, Long categoriaId, List<Long> subcategoriaIds, int page, int size, SesionUsuario sesion);
  ResultadoLanding landing();
  ResultadoMarcadores marcadores();
  void registrarPersonaDonante(RegistroPersonaDonanteForm form, SesionUsuario sesion);
  void registrarDonanteJuridico(RegistroDonanteJuridicoForm form, SesionUsuario sesion);
  void registrarEntidadBeneficiaria(RegistroEntidadForm form, SesionUsuario sesion);
}
