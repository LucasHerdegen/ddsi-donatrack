package com.donatrack.frontend.dto.api.notificaciones;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NotificacionApiResponse(
    String medio,
    String fechaCreacion,
    String contenido,
    String tituloMensaje
) {}
