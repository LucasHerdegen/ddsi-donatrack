package com.donatrack.servicioincentivos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaEvento(
    Long donacionId,
    Long donanteId,
    Long entidadBeneficiariaId) {
}
