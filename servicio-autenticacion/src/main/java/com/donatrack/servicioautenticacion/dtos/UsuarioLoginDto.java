package com.donatrack.servicioautenticacion.dtos;

import jakarta.validation.constraints.NotNull;

public record UsuarioLoginDto(@NotNull String usernameOrEmail, @NotNull String password)
{
}
