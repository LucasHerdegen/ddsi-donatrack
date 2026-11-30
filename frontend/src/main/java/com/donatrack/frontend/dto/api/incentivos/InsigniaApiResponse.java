package com.donatrack.frontend.dto.api.incentivos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InsigniaApiResponse(
    String nombre,
    String descripcion,
    String foto,
    LocalDate fecha,
    String urlPublicacion
) {}
