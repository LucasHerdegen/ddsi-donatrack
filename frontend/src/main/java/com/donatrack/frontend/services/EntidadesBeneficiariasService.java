package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import com.donatrack.frontend.dto.vistas.SubcategoriaDto;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface EntidadesBeneficiariasService {

  EntidadBeneficiariaDto obtenerEntidad(Long id);

  List<NecesidadDto> obtenerNecesidades(Long id);

  void eliminarNecesidad(Long id, Long idEntidad);

  void crearNecesidad(NecesidadMaterialRequestDto dto, Long idEntidad);

  List<DonacionesAsignadasDto> obtenerDonaciones(Long id);

  void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos);

  void reportarInconveniente(Long idDonacion, String motivo);

  void editarNecesidad(NecesidadDto necesidadDto, Long idEntidad);

  void aumentarCantidadNecesidad(Long idNecesidad, Long idEntidad, int nuevaCantidad);

  List<NotificacionDto> obtenerNotificaciones(Long idUsuario);

  void marcarNotificacionComoLeida(Long idNotificacion);

  void marcarTodasNotificacionesComoLeidas(Long idUsuario);

  default void marcarNotificacionLeida(Long idNotificacion) {
    marcarNotificacionComoLeida(idNotificacion);
  }

  default void marcarTodasNotificacionesLeidas(Long idUsuario) {
    marcarTodasNotificacionesComoLeidas(idUsuario);
  }

  List<CoordenadasDto> obternerCoordenadas(Long id);

  List<SubcategoriaDto> obtenerSubcategorias();

  Long obtenerIdSubcategoria(String nombre);
}
