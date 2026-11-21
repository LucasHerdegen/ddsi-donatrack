package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record DonanteDto(
        Long id,
        String nombre,
        String apellido,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime fechaNacimiento,
        Integer documento,
        String genero,
        UbicacionDto ubicacion,
        String razonSocial,
        String rubro,
        TipoDonante tipoDonante
) {
}
