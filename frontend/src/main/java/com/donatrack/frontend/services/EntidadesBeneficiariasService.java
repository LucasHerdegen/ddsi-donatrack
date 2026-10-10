package com.donatrack.frontend.services;

import com.donatrack.frontend.dto.vistas.CoordenadasDto;
import com.donatrack.frontend.dto.vistas.DonacionesAsignadasDto;
import com.donatrack.frontend.dto.vistas.NecesidadDto;
import com.donatrack.frontend.dto.vistas.NotificacionDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EntidadesBeneficiariasService {
    List<NecesidadDto> obtenerNecesidades(Long id);
    void eliminarNecesidad(Long id, Long idEntidad);
    void crearNecesidad(NecesidadDto necesidad,Long id);
    List<DonacionesAsignadasDto> obtenerDonaciones(Long id);
    void confirmacionDeDonacion(Long idDonacion, MultipartFile[] fotos);

    void editarNecesidad(NecesidadDto necesidadDto, Long idEntidad);
    List<NotificacionDto> obtenerNotificaciones(Long idEntidad);
    List<CoordenadasDto> obternerCoordenadas(Long id);
    Long obtenerIdSubcategoria(String nombre);
}
