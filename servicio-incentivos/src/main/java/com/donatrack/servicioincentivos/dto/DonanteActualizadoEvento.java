package com.donatrack.servicioincentivos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteActualizadoEvento(Long donanteId, String nombre) {
}
