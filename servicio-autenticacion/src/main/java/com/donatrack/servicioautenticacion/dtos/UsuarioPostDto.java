package com.donatrack.servicioautenticacion.dtos;

import com.donatrack.servicioautenticacion.domain.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioPostDto(@NotNull(message = "El nombre de usuario es requerido") String username,
                             @NotNull(message = "El email es requerido") @Email(message = "Formato invalido") String email,
                             @NotNull(message = "La password es requerida") @Size(min = 4, max = 50, message = "La password debe tener entre 4 y 50 caracteres") String password,
                             @NotNull(message = "El rol es requerido") Rol rol)
{
}
