package com.donatrack.servicioautenticacion.events;

public record UsuarioRegistradoEvent(Long id, String email, String rol) {
}
