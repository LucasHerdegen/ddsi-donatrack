package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.api.donaciones.EntidadBeneficiariaDto;
import com.donatrack.frontend.dto.api.donaciones.NecesidadMaterialRequestDto;
import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EntidadesBeneficiariasService {
    EntidadBeneficiariaDto obtenerEntidad(Long id);
    List<NecesidadDto> obtenerNecesidades(Long id);
    void eliminarNecesidad(Long id, Long idEntidad);
    void crearNecesidad(NecesidadMaterialRequestDto dto, Long idEntidad);
    List<DonacionesAsignadasDto> obtenerDonaciones(Long id);
    void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos);

    void editarNecesidad(NecesidadDto necesidadDto, Long idEntidad);
    void aumentarCantidadNecesidad(Long idNecesidad, Long idEntidad, int nuevaCantidad);
    List<NotificacionDto> obtenerNotificaciones(Long idEntidad);
    void marcarNotificacionComoLeida(Long idNotificacion);
    void marcarTodasNotificacionesComoLeidas(Long idEntidad);
    List<CoordenadasDto> obternerCoordenadas(Long id);
    Long obtenerIdSubcategoria(String nombre);
}
