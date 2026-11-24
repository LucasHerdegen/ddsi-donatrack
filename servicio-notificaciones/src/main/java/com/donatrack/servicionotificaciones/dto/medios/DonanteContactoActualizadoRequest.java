package com.donatrack.servicionotificaciones.dto.medios;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonanteContactoActualizadoRequest(Long idUsuario, String email, String telefono) {
}
