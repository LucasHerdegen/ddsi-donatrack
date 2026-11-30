package com.donatrack.frontend.dto.api.auth;

public record ClaimsDeToken(
    Long id,
    String username,
    String email,
    String rol
) {
}
