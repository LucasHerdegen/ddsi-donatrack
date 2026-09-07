package com.donatrack.servicioincentivos.dto;

import java.time.LocalDate;

public record DonacionEntregadaRequest(
    Long donacionId,
    Long donanteId,
    Long entidadBeneficiariaId,
    String categoriaBienes,
    int cantidadItems,
    LocalDate fecha
) {}
