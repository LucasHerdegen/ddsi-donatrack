package com.donatrack.servicioincentivos.dto;

public record DonanteParaRankingResponse(
    Long id,
    String nombre,
    int misionesCompletadas
) {}
