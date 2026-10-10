package com.donatrack.frontend.dto.vistas;

import java.time.LocalDate;

public record CoordenadasDto(
        Long id,
        double latitud,
        double longitud,
        String patente,
        LocalDate ultimaActualizacion
) {
}
