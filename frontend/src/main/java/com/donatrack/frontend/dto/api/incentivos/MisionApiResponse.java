package com.donatrack.frontend.dto.api.incentivos;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MisionApiResponse(
    String nombre,
    String descripcion,
    @JsonAlias("cantisdadCompletada") int cantidadCompletada,
    int cantidadTotal,
    InsigniaApiResponse insignia
) {}
