package com.donatrack.frontend.dto.api.auth;

public record CambiarPasswordRequestDto(
    String passwordActual,
    String nuevaPassword
) {
}
