package com.donatrack.servicioincentivos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionEntregadaRequest(
    Long donacionId,
    Long donanteId,
    Long entidadBeneficiariaId,
    String categoriaBienes,
    int cantidadItems,
    LocalDate fecha
) {}
