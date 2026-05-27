package com.donatrack.servicioincentivos.dto;

public record DonanteRankingItemResponse(
    int posicion,
    Long donanteId,
    String nombre,
    int misionesCompletadas
) {}
