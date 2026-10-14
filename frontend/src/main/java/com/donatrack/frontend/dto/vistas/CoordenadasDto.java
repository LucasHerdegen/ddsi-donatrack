package com.donatrack.frontend.dto.vistas;

import java.time.LocalDateTime;

public record CoordenadasDto(
        Long id,
        Double latitud,
        Double longitud,
        String patente,
        LocalDateTime ultimaActualizacion
) {
}
