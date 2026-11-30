package com.donatrack.servicioautenticacion.dtos;

import jakarta.validation.constraints.NotBlank;

public record SocialLoginDto(
    @NotBlank(message = "El token no puede estar vacío")
    String token,

    @NotBlank(message = "El proveedor no puede estar vacío")
    String provider
) {}