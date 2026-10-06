package com.donatrack.frontend.dto.api.auth;

public record UsuarioLoginDto(
    String usernameOrEmail,
    String password
) {
}
