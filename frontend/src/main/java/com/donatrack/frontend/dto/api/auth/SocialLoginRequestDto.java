package com.donatrack.frontend.dto.api.auth;

/**
 * DTO para enviarle al servicio-autenticacion el token del proveedor OAuth2.
 * El servicio lo verifica y devuelve un JWT propio.
 */
public record SocialLoginRequestDto(
    String token,    // id_token de Google o access_token de GitHub
    String provider  // "google" o "github"
) {}
