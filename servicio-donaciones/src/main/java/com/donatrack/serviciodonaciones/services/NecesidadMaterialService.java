package com.donatrack.serviciodonaciones.services;

import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialQueryDto;
import com.donatrack.serviciodonaciones.dtos.necesidades.NecesidadMaterialRequestDto;
import com.donatrack.serviciodonaciones.security.JwtUserDto;
import java.util.List;

public interface NecesidadMaterialService {

  NecesidadMaterialDto registrarNecesidad(Long idEntidad, NecesidadMaterialRequestDto dto);

  List<NecesidadMaterialDto> getNecesidadesPorEntidad(
      Long idEntidad,
      NecesidadMaterialQueryDto query);

  void aumentarCantidadNecesidad(Long idEntidad, Long idNecesidad, int nuevaCantidad);

  void validarAccesoEntidad(Long idEntidad, JwtUserDto user);
}
