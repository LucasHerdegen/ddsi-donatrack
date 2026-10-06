package com.donatrack.frontend.dto.api.auth;

public record UsuarioDto(
    Long id,
    String username,
    String email,
    String rol
) {
}
