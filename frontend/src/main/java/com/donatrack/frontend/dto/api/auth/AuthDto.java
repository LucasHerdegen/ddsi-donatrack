package com.donatrack.frontend.dto.api.auth;

public record AuthDto(
    String token,
    String tokenType,
    Long expiresIn
) {
}
