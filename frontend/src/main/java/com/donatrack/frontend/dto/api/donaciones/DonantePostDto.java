package com.donatrack.frontend.dto.api.donaciones;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record DonantePostDto(
    String tipoDonante,
    String razonSocial,
    String rubro,
    String nombre,
    String apellido,

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime fechaNacimiento,

    Long documento,
    String genero,
    UbicacionDto ubicacion
) {
}
