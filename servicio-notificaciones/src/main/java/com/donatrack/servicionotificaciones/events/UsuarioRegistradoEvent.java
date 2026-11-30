package com.donatrack.servicionotificaciones.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioRegistradoEvent(Long id, String email, String rol) {
}
