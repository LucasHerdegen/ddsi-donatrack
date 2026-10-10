package com.donatrack.frontend.dto.vistas;

public record DonanteRankingDto(
        Long posicion,
        Long donanteId,
        String nombre,
        Long cantidadMisionesCompletadas
) {
}
