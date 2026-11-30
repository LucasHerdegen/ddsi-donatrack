package com.donatrack.frontend.dto.api.incentivos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CategoriaDonanteApiResponse(
    String nombre,
    boolean actual,
    boolean alcanzada
) {}
