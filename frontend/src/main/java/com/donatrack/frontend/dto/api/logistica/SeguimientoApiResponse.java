package com.donatrack.frontend.dto.api.logistica;

public record SeguimientoApiResponse(
    Long entregaId,
    String camionId,
    String patente,
    Double latitud,
    Double longitud,
    String ultimaActualizacion
) {}
