package com.donatrack.frontend.dto.api.auth;

public record UsuarioPostDto(
    String username,
    String email,
    String password,
    String rol
) {
}
