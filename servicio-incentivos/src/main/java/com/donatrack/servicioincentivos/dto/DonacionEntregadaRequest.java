package com.donatrack.servicioincentivos.dto;

public record DonacionEntregadaRequest(
    Long donanteId,
    Long entidadBeneficiariaId
) {}
