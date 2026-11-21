package com.donatrack.servicioautenticacion.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CambiarPasswordRequestDto(
    @NotBlank(message = "La contraseña actual es requerida") String passwordActual,
    @NotBlank(message = "La nueva contraseña es requerida")
    @Size(min = 8, max = 50, message = "La nueva contraseña debe tener entre 8 y 50 caracteres")
    String nuevaPassword) {
}
