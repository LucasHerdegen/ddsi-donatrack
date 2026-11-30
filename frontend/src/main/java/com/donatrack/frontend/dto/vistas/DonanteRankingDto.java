package com.donatrack.frontend.dto.vistas;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteRankingDto(
        Long posicion,
        Long donanteId,
        String nombre,
        @JsonAlias({"misionesCompletadas", "cantidadMisionesCompletadas"}) Long cantidadMisionesCompletadas
) {
}
