package com.donatrack.servicioincentivos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionFallidaEvento(Long donacionId, String motivo) {
}
