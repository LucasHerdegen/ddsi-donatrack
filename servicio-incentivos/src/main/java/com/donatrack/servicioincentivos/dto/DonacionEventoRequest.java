package com.donatrack.servicioincentivos.dto;

import java.time.LocalDate;

public record DonacionEventoRequest(
    Long donacionId,
    Long donanteId,
    String categoriaBienes,
    int cantidadItems,
    String estado,
    String entidadBeneficiaria,
    LocalDate fecha
) {}
