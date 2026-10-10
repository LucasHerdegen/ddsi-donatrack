package com.donatrack.frontend.dto.api.incentivos;

public record MisionApiResponse(
    String nombre,
    String descripcion,
    int cantisdadCompletada,
    int cantidadTotal,
    InsigniaApiResponse insignia
) {}
