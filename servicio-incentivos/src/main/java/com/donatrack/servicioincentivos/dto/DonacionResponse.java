package com.donatrack.servicioincentivos.dto;

import java.time.LocalDate;

public record DonacionResponse(
    Long id,
    Long entidadBeneficiariaId,
    String categoria,
    String estado,
    LocalDate fecha,
    int cantidadItems
) {}
