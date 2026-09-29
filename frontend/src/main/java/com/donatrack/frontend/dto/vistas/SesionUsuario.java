package com.donatrack.frontend.dto.vistas;

public record SesionUsuario(
    String username,
    String rol,
    String token,
    boolean simulada
) {
}
