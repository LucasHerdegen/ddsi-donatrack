package com.donatrack.frontend.dto.vistas;

import com.donatrack.frontend.config.FlexibleLocalDateTimeDeserializer;
import com.donatrack.frontend.dto.api.donaciones.UbicacionDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteDto(
        Long id,
        String nombre,
        String apellido,
        @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
        LocalDateTime fechaNacimiento,
        Integer documento,
        String genero,
        UbicacionDto ubicacion,
        String razonSocial,
        String rubro,
        TipoDonante tipoDonante
) {
}
